// mongosh fixture only. The two bodies are fixed synthetic markers, unrelated to /chat.
const path = require('path');
const strict = require('node:assert/strict');
const {AHP_DB: name, AHP_PORT: port, AHP_PATH: directory, AHP_PHASE: phase} = process.env;
strict.match(name, /^ahp_[a-f0-9]{32}$/);
const uri = 'mongodb://127.0.0.1:' + Number(port) + '/' + name + '?directConnection=true&retryWrites=false&serverSelectionTimeoutMS=1000';
const passed = [];
function sameValues(actual, expected) { strict.equal(JSON.stringify(actual), JSON.stringify(expected)); }
function done(id) { passed.push(id); }
function owner(id) { return Long.fromNumber(id); }
const a = owner(101), b = owner(202);
const time = new Date('2026-01-01T00:00:00Z');
const day90 = 90 * 86400000;
const later = ms => new Date(time.getTime() + ms);

function exercise() {
  if (phase === 'offline') {
    let unavailable = false;
    try { new Mongo(uri).getDB(name).runCommand({ping:1}); }
    catch (error) { unavailable = /ECONNREFUSED|server selection|connect/i.test(String(error)); }
    strict.ok(unavailable);
    print('AHP ' + JSON.stringify({phase, passed:['S07a-loopback-offline']}));
    return;
  }
  const conn = new Mongo(uri), admin = conn.getDB('admin'), d = conn.getDB(name);
  strict.equal(path.resolve(admin.runCommand({getCmdLineOpts:1}).parsed.storage.dbPath), path.resolve(directory));
  const hello = admin.runCommand({hello:1});
  strict.ok(hello.isWritablePrimary && !hello.setName && hello.msg !== 'isdbgrid');
  const heads = d.cuoc_tu_van, slots = d.luot_tu_van;
  const w = {writeConcern:{w:1,j:true}};
  const scope = (o,id) => ({maNguoiDung:o,maCuoc:id});
  function conversation(o,id) {
    const k=scope(o,id);
    heads.insertOne({...k,state:'CREATING',epoch:1,version:0,last:0,createdAt:time},w);
    slots.insertMany(Array.from({length:32},(_,i)=>({...k,epoch:1,seq:i+1})),w);
    strict.equal(heads.updateOne({...k,state:'CREATING'},{$set:{state:'ACTIVE'}},w).modifiedCount,1);
  }
  function reserve(o,id,key) {
    const k=scope(o,id), head=heads.findOne({...k,state:'ACTIVE'});
    if (!head) return 'UNAVAILABLE';
    const existing=slots.findOne({...k,epoch:head.epoch,key,seq:{$lte:head.last}});
    if (existing) return 'REPLAY';
    if (head.pending) return head.pending.key===key?'PENDING':'BUSY';
    if (head.last>=32) return 'FULL';
    const pending={key,seq:head.last+1,q:{text:'MARKER-Q',at:time,end:later(day90)},
                   a:{text:'MARKER-A',at:later(1000),end:later(day90+1000)}};
    const changed=heads.updateOne({...k,state:'ACTIVE',epoch:head.epoch,version:head.version,pending:{$exists:false}},
      {$set:{pending},$inc:{version:1}},w);
    return changed.matchedCount?'RESERVED':'RETRY';
  }
  function materialize(k,head) {
    const p=head.pending;
    return slots.updateOne({...k,epoch:head.epoch,seq:p.seq,key:{$exists:false}},
      {$set:{key:p.key,q:p.q,a:p.a}},w).matchedCount;
  }
  function publish(o,id) {
    const k=scope(o,id),head=heads.findOne({...k,state:'ACTIVE'});
    if (!head || !head.pending) return false;
    const p=head.pending;
    materialize(k,head);
    if (!slots.findOne({...k,epoch:head.epoch,seq:p.seq,key:p.key})) return false;
    return heads.updateOne({...k,state:'ACTIVE',epoch:head.epoch,version:head.version,'pending.key':p.key},
      {$max:{last:p.seq},$unset:{pending:''},$inc:{version:1}},w).matchedCount===1;
  }
  function page(o,id,at,before=33,limit=20) {
    const k=scope(o,id),h=heads.findOne({...k,state:'ACTIVE'});
    if (!h) return [];
    const list=slots.find({...k,epoch:h.epoch,seq:{$lt:before,$lte:h.last},
      $or:[{'q.end':{$gt:at}},{'a.end':{$gt:at}}]}).sort({seq:-1}).limit(limit).toArray();
    if (!heads.findOne({...k,state:'ACTIVE',epoch:h.epoch})) return [];
    return list.map(t=>({seq:t.seq,sides:['q','a'].filter(side=>t[side] && t[side].end>at)}));
  }
  function mark(o,id) {
    return heads.updateOne({...scope(o,id),state:'ACTIVE'},
      {$set:{state:'DELETING'},$inc:{epoch:1,version:1},$unset:{pending:''}},w).matchedCount;
  }
  if (phase==='seed') {
    sameValues(d.getCollectionNames(),[]);
    const message = maxLength => ({
      bsonType:'object',required:['text','at','end'],additionalProperties:false,
      properties:{text:{bsonType:'string',maxLength},at:{bsonType:'date'},end:{bsonType:'date'}}
    });
    d.createCollection('luot_tu_van',{validator:{$jsonSchema:{
      bsonType:'object',required:['maNguoiDung','maCuoc','seq','epoch'],additionalProperties:false,
      properties:{_id:{bsonType:'objectId'},maNguoiDung:{bsonType:'long'},maCuoc:{bsonType:'string',maxLength:64},
        epoch:{bsonType:'int'},seq:{bsonType:'int',minimum:1,maximum:32},key:{bsonType:'string',maxLength:64},
        q:message(500),a:message(4096)}
    }}});
    heads.createIndex({maNguoiDung:1,maCuoc:1},{unique:true});
    heads.createIndex({maNguoiDung:1,state:1,createdAt:-1,maCuoc:-1});
    slots.createIndex({maNguoiDung:1,maCuoc:1,seq:-1},{unique:true});
    slots.createIndex({maNguoiDung:1,maCuoc:1,key:1},{unique:true,partialFilterExpression:{key:{$type:'string'}}});
    conversation(a,'C1');conversation(b,'C2'); done('S01-standalone-indexes');
    for (const [side,limit] of [['q',500],['a',4096]]) {
      let rejected=false;
      try {slots.updateOne({...scope(a,'C1'),seq:32},{$set:{[side]:{text:'X'.repeat(limit+1),at:time,end:later(day90)}}},w);}
      catch(e){rejected=e.code===121;}
      strict.ok(rejected);strict.equal(slots.countDocuments({...scope(a,'C1'),[side]:{$exists:true}}),0);
    }
    done('S09-oversize-bson-rejected');
    strict.equal(reserve(a,'C1','K1'),'RESERVED');strict.ok(publish(a,'C1'));
    strict.equal(reserve(a,'C1','K1'),'REPLAY');strict.equal(slots.countDocuments({...scope(a,'C1'),key:'K1'}),1);
    let duplicate=false;
    try {slots.updateOne({...scope(a,'C1'),seq:2},{$set:{key:'K1'}},w);}
    catch(e){duplicate=e.code===11000;}
    strict.ok(duplicate);done('S02-replay-and-unique');
    sameValues(page(b,'C1',time),[]);strict.equal(reserve(b,'C1','KX'),'UNAVAILABLE');
    strict.equal(mark(b,'C1'),0);strict.equal(page(a,'C1',time).length,1);
    strict.equal(reserve(b,'C2','K1'),'RESERVED');strict.ok(publish(b,'C2'));done('S03-owner-predicates');
    strict.equal(reserve(a,'C1','K2'),'RESERVED');
    strict.equal(page(a,'C1',time).length,1);
    strict.equal(materialize(scope(a,'C1'),heads.findOne(scope(a,'C1'))),1);
    strict.equal(page(a,'C1',time).length,1);done('S04-interrupted-before-publication');
  } else {
    strict.equal(phase,'recover');
    strict.equal(reserve(a,'C1','K2'),'PENDING');strict.ok(publish(a,'C1'));
    strict.equal(reserve(a,'C1','K2'),'REPLAY');done('S07b-restart-and-repair');
    const first=page(a,'C1',time,33,1);
    sameValues(first.map(t=>t.seq),[2]);
    sameValues(page(a,'C1',time,first[0].seq,1).map(t=>t.seq),[1]);done('S05-cursor-tied-times');
    sameValues(page(a,'C1',later(day90)).map(t=>t.sides),[['a'],['a']]);
    sameValues(page(a,'C1',later(day90+1000)),[]);strict.equal(slots.countDocuments({...scope(a,'C1'),'q.text':'MARKER-Q'}),2);
    for(const side of ['q','a']) {
      const cond={...scope(a,'C1'),[side+'.end']:{$lte:later(day90)}};
      for(const s of slots.find(cond).limit(1).toArray())
        strict.equal(slots.updateOne({...cond,seq:s.seq},{$unset:{[side]:''}},w).modifiedCount,1);
    }
    strict.equal(slots.countDocuments({...scope(a,'C1'),'q.text':'MARKER-Q'}),1);
    sameValues(page(a,'C1',later(day90)).map(t=>t.sides),[['a'],['a']]);done('S06-expiry-before-cleanup');
    strict.equal(reserve(a,'C1','K3'),'RESERVED');
    const old=heads.findOne(scope(a,'C1'));strict.equal(mark(a,'C1'),1);
    sameValues(page(a,'C1',time),[]);strict.equal(reserve(a,'C1','K4'),'UNAVAILABLE');strict.equal(publish(a,'C1'),false);
    // An already authorized projector can finish copying into an old slot during cleanup.
    strict.equal(materialize(scope(a,'C1'),old),1);strict.equal(page(a,'C1',time).length,0);
    const k=scope(a,'C1');
    while(slots.countDocuments(k)>0) {
      const ids=slots.find(k,{_id:1}).limit(8).toArray().map(t=>t._id);
      slots.deleteMany({...k,_id:{$in:ids}},w);
    }
    strict.equal(heads.deleteOne({...k,state:'DELETING'},w).deletedCount,1);
    strict.equal(materialize(k,old),0);strict.equal(reserve(a,'C1','K3'),'UNAVAILABLE');
    strict.equal(page(b,'C2',time).length,1);done('S08-delete-fence-and-late-worker');
  }
  print('AHP ' + JSON.stringify({phase,mongo:d.version(),passed}));
}
exercise();
