package com.beautyshop.repository;

import com.beautyshop.config.GioVietNam;

import com.mongodb.MongoWriteException;
import com.mongodb.WriteConcern;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.model.IndexOptions;
import com.mongodb.client.model.UpdateOptions;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.UUID;
import org.bson.Document;
import org.bson.conversions.Bson;
import org.bson.types.ObjectId;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.stereotype.Repository;
import static com.mongodb.client.model.Filters.*;
import static com.mongodb.client.model.Indexes.*;
import static com.mongodb.client.model.Projections.*;
import static com.mongodb.client.model.Updates.*;

@Repository
public class LichSuTuVan_Store {
    public static final int MAX_TURNS = 32;
    private static final int PAGE = 10;
    private static final Duration RETENTION = Duration.ofDays(90);
    private final MongoTemplate mongo;
    private final Clock clock;
    private volatile boolean indexed;
    private final String ledgerName;
    private final String ledgerUuid;

    @Autowired
    public LichSuTuVan_Store(MongoTemplate mongo,
        @org.springframework.beans.factory.annotation.Value("${app.history.ledger-db:}") String ledgerName,
        @org.springframework.beans.factory.annotation.Value("${app.history.ledger-uuid:}") String ledgerUuid) {
        this(mongo,Clock.systemUTC(),ledgerName,ledgerUuid);
    }
    public LichSuTuVan_Store(MongoTemplate mongo, Clock clock, String ledgerName, String ledgerUuid) {
        this.mongo = mongo;
        this.clock = clock;
        this.ledgerName = ledgerName;
        this.ledgerUuid = ledgerUuid;
    }

    public record Cuoc(String id, Instant createdAt) {
        public String ngayTaoHienThi() { return GioVietNam.hienThi(createdAt); }
    }
    public record Tin(int seq, String question, String answer) {}
    public record Trang<T>(List<T> rows, String next) {}
    public enum KetQua { SAVED, REPLAY, CONFLICT, FULL, UNAVAILABLE }

    private MongoCollection<Document> heads() { return mongo.getCollection("cuoc_tu_van").withWriteConcern(WriteConcern.JOURNALED); }
    private MongoCollection<Document> slots() { return mongo.getCollection("luot_tu_van").withWriteConcern(WriteConcern.JOURNALED); }
    public boolean activationAllowed(boolean requested) {
        if (!requested) return false;
        if (ledgerConfigured()) return true;
        org.slf4j.LoggerFactory.getLogger(getClass()).warn("AI-HISTORY chưa kích hoạt do thiếu cấu hình ledger độc lập hợp lệ.");
        return false;
    }

    private boolean ledgerConfigured() {
        return ledgerName.matches("[A-Za-z0-9_-]{1,63}") && !ledgerName.equalsIgnoreCase(mongo.getDb().getName())
            && ledgerUuid.matches("(?i)[0-9a-f]{8}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{12}");
    }

    private MongoCollection<Document> receipts() {
        if (!ledgerConfigured()) throw new IllegalStateException("History ledger not configured");
        var db = mongo.getMongoDatabaseFactory().getMongoDatabase(ledgerName);
        var metadata = db.listCollections(org.bson.BsonDocument.class).filter(eq("name","bien_nhan_xoa")).first();
        if (metadata == null || !metadata.getDocument("info").getBinary("uuid").asUuid().equals(UUID.fromString(ledgerUuid)))
            throw new IllegalStateException("History ledger identity not verified");
        return db.getCollection("bien_nhan_xoa").withWriteConcern(WriteConcern.JOURNALED);
    }

    private void indices() {
        var ledger = receipts();
        if (!indexed) ensureIndexes(ledger);
    }

    private synchronized void ensureIndexes(MongoCollection<Document> ledger) {
        if (indexed) return;
        var indexes = ledger.listIndexes().into(new ArrayList<>());
        var ownerKey = new Document("maNguoiDung",1).append("maCuoc",1);
        boolean unique = indexes.stream().anyMatch(i -> ownerKey.equals(i.get("key"))
            && Boolean.TRUE.equals(i.get("unique")) && !i.containsKey("partialFilterExpression"));
        boolean ttl = indexes.stream().anyMatch(i -> new Document("deletedAt",1).equals(i.get("key"))
            && i.get("expireAfterSeconds") instanceof Number seconds && seconds.doubleValue()==Duration.ofDays(45).toSeconds()
            && !i.containsKey("partialFilterExpression"));
        if (!unique || !ttl) throw new IllegalStateException("History ledger indexes not verified");
        heads().createIndex(ascending("maNguoiDung","maCuoc"), new IndexOptions().unique(true));
        heads().createIndex(compoundIndex(ascending("maNguoiDung","state"), descending("maCuoc")));
        heads().createIndex(ascending("maNguoiDung","workAt"));
        slots().createIndex(compoundIndex(ascending("maNguoiDung","maCuoc"),descending("seq")), new IndexOptions().unique(true));
        slots().createIndex(ascending("maNguoiDung","maCuoc","key"),
            new IndexOptions().unique(true).partialFilterExpression(type("key",org.bson.BsonType.STRING)));
        indexed = true;
    }
    private static Bson scope(long owner, String id) { return and(eq("maNguoiDung",owner),eq("maCuoc",id)); }
    private Document identity(long owner,String id) { return new Document("maNguoiDung",owner).append("maCuoc",id); }
    private Date now() { return Date.from(clock.instant()); }

    public String create(long owner) {
        indices();
        String id = new ObjectId().toHexString();
        Date at = now();
        heads().insertOne(identity(owner,id).append("schema",1).append("state","CREATING").append("version",0)
            .append("createdAt",at).append("last",0).append("workAt",Date.from(at.toInstant().plusSeconds(3600))));
        var empty = new ArrayList<Document>(MAX_TURNS);
        for (int i=1;i<=MAX_TURNS;i++) empty.add(identity(owner,id).append("seq",i));
        slots().insertMany(empty);
        if (heads().updateOne(and(scope(owner,id),eq("state","CREATING")),set("state","ACTIVE")).getModifiedCount()!=1) {
            slots().deleteMany(and(scope(owner,id),exists("key",false)));
            throw new IllegalStateException("history creation interrupted");
        }
        return id;
    }

    private Document message(String text, Instant at) {
        return new Document("text",text).append("at",Date.from(at)).append("end",Date.from(at.plus(RETENTION)));
    }

    public KetQua append(long owner, String id, UUID key, String question, Instant asked, String answer, Instant answered) {
        if (question.isBlank() || question.length()>500 || answer.isBlank() || answer.length()>4096)
            return KetQua.UNAVAILABLE;
        indices();
        Bson k = scope(owner,id);
        String token = key.toString();
        for (int attempt=0;attempt<5;attempt++) {
            Document head = heads().find(and(k,eq("state","ACTIVE"))).first();
            if (head==null) return KetQua.UNAVAILABLE;
            Document pending = head.get("pending",Document.class);
            if (pending!=null) {
                publish(k,head);
                continue;
            }
            int last = head.getInteger("last");
            Document old = slots().find(and(k,eq("key",token),lte("seq",last))).first();
            if (old!=null) {
                Document q = old.get("q",Document.class);
                return q!=null && q.getDate("end").after(now()) && question.equals(q.getString("text"))
                    ? KetQua.REPLAY : KetQua.CONFLICT;
            }
            if (last>=MAX_TURNS) return KetQua.FULL;
            var turn = new Document("key",token).append("seq",last+1)
                .append("q",message(question,asked)).append("a",message(answer,answered));
            var cas = and(k,eq("state","ACTIVE"),eq("version",head.getInteger("version")),exists("pending",false));
            Date at = now();
            if (heads().updateOne(cas,combine(set("pending",turn),set("workAt",at),inc("version",1))).getModifiedCount()==1) {
                head.put("pending",turn);
                head.put("version",head.getInteger("version")+1);
                if (publish(k,head)) return KetQua.SAVED;
            }
        }
        return KetQua.UNAVAILABLE;
    }

    private boolean publish(Bson k, Document head) {
        Document p = head.get("pending",Document.class);
        int seq = p.getInteger("seq");
        String key = p.getString("key");
        // Copy only into a pre-existing slot. Even a stalled projector cannot insert after deletion.
        var fields = new Document("key",new Document("$literal",key));
        for (String side : List.of("q","a")) {
            Document m = p.get(side,Document.class);
            fields.append(side,new Document("$cond",List.of(new Document("$gt",List.of(m.getDate("end"),"$$NOW")),
                new Document("$literal",m),"$$REMOVE")));
        }
        Bson slot = and(k,eq("seq",seq));
        slots().updateOne(and(slot,exists("key",false)),List.of(new Document("$set",fields)));
        if (slots().countDocuments(and(slot,eq("key",key)))!=1) return false;
        return heads().updateOne(and(k,eq("state","ACTIVE"),eq("version",head.getInteger("version")),
            eq("pending.key",key)), combine(set("last",seq),max("maxEnd",p.get("a",Document.class).getDate("end")),
            set("workAt",now()),unset("pending"),inc("version",1))).getModifiedCount()==1;
    }

    public Trang<Cuoc> list(long owner,String before) {
        indices();
        var filter = and(eq("maNguoiDung",owner),eq("state","ACTIVE"),gt("maxEnd",now()));
        if (before!=null) filter=and(filter,lt("maCuoc",before));
        var docs=heads().find(filter).projection(include("maCuoc","createdAt","maxEnd"))
            .sort(descending("maCuoc")).limit(PAGE+1).into(new ArrayList<>());
        boolean more=docs.size()>PAGE;
        if (more) docs.removeLast();
        var rows=docs.stream().filter(d->d.getDate("maxEnd").after(now()))
            .map(d->new Cuoc(d.getString("maCuoc"),d.getDate("createdAt").toInstant())).toList();
        return new Trang<>(rows,more?docs.getLast().getString("maCuoc"):null);
    }

    public Trang<Tin> detail(long owner,String id,int before) {
        indices();
        Bson k=scope(owner,id), active=and(k,eq("state","ACTIVE"));
        Document head=heads().find(active).projection(include("last")).first();
        if (head==null) return null;
        Date at=now();
        var docs=slots().find(and(k,lt("seq",before),lte("seq",head.getInteger("last")),
            or(gt("q.end",at),gt("a.end",at)))).sort(descending("seq")).limit(PAGE+1).into(new ArrayList<>());
        boolean more=docs.size()>PAGE;
        if (more) docs.removeLast();
        if (heads().countDocuments(active)==0) return null;
        var rows=new ArrayList<Tin>();
        Date cutoff=now();
        for (Document d : docs) {
            String q=visible(d,"q",cutoff), a=visible(d,"a",cutoff);
            if(q!=null || a!=null) rows.add(new Tin(d.getInteger("seq"),q,a));
        }
        return new Trang<>(List.copyOf(rows),more?docs.getLast().getInteger("seq").toString():null);
    }
    private static String visible(Document turn,String side,Date at) {
        Document m=turn.get(side,Document.class);
        return m!=null && m.getDate("end").after(at)?m.getString("text"):null;
    }

    private void receipt(long owner,String id) {
        Bson k=scope(owner,id);
        try {
            receipts().updateOne(k,combine(setOnInsert("maNguoiDung",owner),setOnInsert("maCuoc",id),
                setOnInsert("deletedAt",now()),setOnInsert("schema",1)),new UpdateOptions().upsert(true));
        } catch (MongoWriteException e) {
            if(e.getCode()!=11000 || receipts().countDocuments(k)!=1) throw e;
        }
    }
    public boolean delete(long owner,String id) {
        indices();
        Bson k=scope(owner,id);
        var changed=heads().updateOne(and(k,eq("state","ACTIVE")),combine(set("state","DELETING"),
            set("workAt",now()),unset("pending"),inc("version",1)));
        if(changed.getMatchedCount()==0 && heads().countDocuments(and(k,eq("state","DELETING")))==0)
            return receipts().countDocuments(k)>0;
        receipt(owner,id);
        return true;
    }

    public record DonDep(int visited,long backlog,long oldestSeconds) {}
    public DonDep clean(long owner) {
        indices();
        Date at=now();
        Bson due=and(eq("maNguoiDung",owner),lte("workAt",at));
        var batch=heads().find(due).sort(ascending("workAt")).limit(32).into(new ArrayList<>());
        long oldest=batch.isEmpty()?0:Duration.between(batch.getFirst().getDate("workAt").toInstant(),at.toInstant()).toSeconds();
        for (Document h:batch) {
            String id=h.getString("maCuoc");
            Bson k=scope(owner,id);
            Bson unchanged=and(k,eq("version",h.getInteger("version")),eq("state",h.getString("state")));
            if (!"ACTIVE".equals(h.getString("state"))) {
                if ("DELETING".equals(h.getString("state"))) receipt(owner,id);
                // Claim stale creation before touching slots, against a concurrent activation.
                if ("CREATING".equals(h.getString("state"))) {
                    heads().updateOne(unchanged,combine(set("state","DELETING"),inc("version",1)));
                    continue;
                }
                slots().deleteMany(k); // strictly bounded by the 32 unique, preallocated sequences
                heads().deleteOne(unchanged);
            } else if(h.containsKey("pending")) {
                publish(k,h);
            } else {
                for(String side:List.of("q","a"))
                    slots().updateMany(and(k,lte(side+".end",at)),unset(side));
                Date end=null;
                Date next=Date.from(at.toInstant().plusSeconds(3600));
                for(Document turn:slots().find(and(k,lte("seq",h.getInteger("last")))).projection(include("q.end","a.end"))) {
                    for(String side:List.of("q","a")) {
                        Document message=turn.get(side,Document.class);
                        if(message==null) continue;
                        Date expiry=message.getDate("end");
                        if(end==null || expiry.after(end)) end=expiry;
                        if(expiry.before(next)) next=expiry;
                    }
                }
                if (end==null) {
                    heads().updateOne(unchanged,combine(set("state","DELETING"),set("workAt",at),inc("version",1)));
                } else {
                    heads().updateOne(unchanged,combine(set("workAt",next),set("maxEnd",end)));
                }
            }
        }
        return new DonDep(batch.size(),heads().countDocuments(due),oldest);
    }
}
