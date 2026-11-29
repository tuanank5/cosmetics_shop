// Run offline after restoring the two collections to a fresh quarantine namespace.
// The operator supplies an independently verified receipt ledger and SQL owner export.
const fs = require('fs');
const assert = require('node:assert/strict');
const env = process.env;
const target = env.HISTORY_RESTORE_DB;
assert.match(target, /^[A-Za-z0-9_]+_restore_[a-f0-9]{32}$/);
assert.match(env.HISTORY_LEDGER_DB, /^[A-Za-z0-9_]+$/);
assert.notEqual(target, env.HISTORY_LEDGER_DB);
const manifest = JSON.parse(fs.readFileSync(env.HISTORY_RESTORE_MANIFEST, 'utf8'));
assert.equal(manifest.schema, 1);
assert.equal(manifest.restoreDb, target);
assert.equal(manifest.ledgerDb, env.HISTORY_LEDGER_DB);
const snapshot = Date.parse(manifest.snapshotUtc);
const through = Date.parse(manifest.ledgerVerifiedUtc);
assert.ok(snapshot <= through && through <= Date.now() && Date.now() - snapshot <= 30*86400000);
assert.equal(manifest.writesFenced, true);
const allowed = new Set(manifest.ownerIds.map(String));
const restored = db.getSiblingDB(target);
const ledger = db.getSiblingDB(env.HISTORY_LEDGER_DB);
assert.match(env.HISTORY_LEDGER_UUID,/^[a-f0-9]{8}(-[a-f0-9]{4}){3}-[a-f0-9]{12}$/i);
assert.equal(manifest.ledgerUuid,env.HISTORY_LEDGER_UUID);
const receiptInfo=ledger.getCollectionInfos({name:'bien_nhan_xoa'})[0];
assert.ok(receiptInfo?.info?.uuid,'Missing independent receipt collection');
assert.equal(Buffer.from(receiptInfo.info.uuid.buffer).toString('hex'),env.HISTORY_LEDGER_UUID.toLowerCase().replaceAll('-',''));
const heads = restored.cuoc_tu_van;
const slots = restored.luot_tu_van;
const hasIndex = (col, fields, unique) => col.getIndexes().some(i =>
    JSON.stringify(i.key) === JSON.stringify(fields) && !!i.unique === unique);
assert.ok(hasIndex(heads,{maNguoiDung:1,maCuoc:1},true));
assert.ok(hasIndex(heads,{maNguoiDung:1,state:1,maCuoc:-1},false));
assert.ok(hasIndex(heads,{maNguoiDung:1,workAt:1},false));
assert.ok(hasIndex(slots,{maNguoiDung:1,maCuoc:1,seq:-1},true));
assert.ok(slots.getIndexes().some(i => i.unique && i.key.key===1 && i.key.maNguoiDung===1 &&
    i.key.maCuoc===1 && ['string',2].includes(i.partialFilterExpression?.key?.$type)));
for (const col of [heads,slots]) {
    for (const o of col.distinct('maNguoiDung')) assert.ok(allowed.has(o.toString()),'Verify SQL owner mapping');
}
const w = {writeConcern:{w:1,j:true}};
let deleted=0, kept=0;
for (const owner of allowed) {
    const maNguoiDung=Long.fromString(owner);
    const cursor=heads.find({maNguoiDung}).sort({_id:1});
    while(cursor.hasNext()) {
        const h=cursor.next();
        const k={maNguoiDung,maCuoc:h.maCuoc};
        assert.equal(h.schema,1);
        assert.match(h.maCuoc,/^[a-f0-9]{24}$/);
        assert.ok(['ACTIVE','DELETING','CREATING'].includes(h.state));
        assert.ok(Number.isInteger(h.last) && h.last>=0 && h.last<=32);
        const cutoff=new Date();
        if (ledger.bien_nhan_xoa.countDocuments(k) || h.state!=='ACTIVE') {
            slots.deleteMany(k,w); heads.deleteOne(k,w); deleted++; continue;
        }
        // Resume a reserved pair with the same key. A partial slot is never published twice.
        if (h.pending) {
            const p=h.pending;
            assert.equal(p.seq,h.last+1);
            const slot=slots.findOne({...k,seq:p.seq});
            assert.ok(slot && (!slot.key || slot.key===p.key));
            if (!slot.key) slots.updateOne({...k,seq:p.seq,key:{$exists:false}},{$set:{key:p.key,q:p.q,a:p.a}},w);
            heads.updateOne(k,{$set:{last:p.seq},$unset:{pending:''},$inc:{version:1}},w);
            h.last=p.seq;
        }
        for (const side of ['q','a']) slots.updateMany({...k,[side+'.end']:{$lte:cutoff}},{$unset:{[side]:''}},w);
        const rows=slots.find(k).toArray();
        assert.equal(rows.length,32);
        let maxEnd=null;
        for (const t of rows) {
            assert.ok(t.seq>=1 && t.seq<=32);
            if(t.seq<=h.last) assert.ok(t.key);
            else assert.ok(!t.key && !t.q && !t.a);
            if(t.q) assert.ok(typeof t.q.text==='string' && t.q.text.length<=500);
            if(t.a) assert.ok(typeof t.a.text==='string' && t.a.text.length<=4096);
            for(const m of [t.q,t.a].filter(Boolean)) {
                assert.ok(m.end.getTime()===m.at.getTime()+90*86400000);
                if(!maxEnd || m.end>maxEnd) maxEnd=m.end;
            }
        }
        if(!maxEnd) {
            heads.updateOne(k,{$set:{state:'DELETING'},$unset:{pending:''}},w);
            slots.deleteMany(k,w); heads.deleteOne(k,w); deleted++;
        }
        else { heads.updateOne(k,{$set:{maxEnd,workAt:cutoff}},w); kept++; }
    }
    for (const id of slots.distinct('maCuoc',{maNguoiDung}))
        assert.equal(heads.countDocuments({maNguoiDung,maCuoc:id}),1);
}
print('AI-HISTORY reconciliation complete '+JSON.stringify({schema:1,deleted,kept}));
