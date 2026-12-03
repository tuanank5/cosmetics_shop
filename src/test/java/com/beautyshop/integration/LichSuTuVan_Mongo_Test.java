package com.beautyshop.integration;

import com.beautyshop.ai.AiMetrics;
import com.beautyshop.repository.LichSuTuVan_Store;
import com.beautyshop.security.NguoiDungDetails_Service;
import com.beautyshop.security.PhienNguoiDung;
import com.mongodb.client.MongoClients;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.*;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.*;
import org.bson.Document;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import static com.mongodb.client.model.Filters.*;
import static com.mongodb.client.model.Updates.*;
import static com.beautyshop.repository.LichSuTuVan_Store.KetQua.*;
import static org.assertj.core.api.Assertions.*;
import static org.hamcrest.Matchers.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(webEnvironment=SpringBootTest.WebEnvironment.RANDOM_PORT,properties={
    "spring.jpa.hibernate.ddl-auto=validate","app.ai.enabled=false","app.history.enabled=true","app.history.cleanup-enabled=false"})
@AutoConfigureMockMvc
@EnabledIfEnvironmentVariable(named="AI_HISTORY_IT",matches="true")
class LichSuTuVan_Mongo_Test {
    static LichSuMongoFixture fixture;
    static String ledgerName;
    static String ledgerUuid;
    @DynamicPropertySource static void db(DynamicPropertyRegistry props) throws Exception {
        fixture=new LichSuMongoFixture();
        ledgerName="fixture_ledger_"+UUID.randomUUID().toString().replace("-","");
        try(var client=MongoClients.create(fixture.uri())) {
            var db=client.getDatabase(ledgerName);
            var receipts=db.getCollection("bien_nhan_xoa");
            receipts.createIndex(new Document("maNguoiDung",1).append("maCuoc",1),new com.mongodb.client.model.IndexOptions().unique(true));
            receipts.createIndex(new Document("deletedAt",1),new com.mongodb.client.model.IndexOptions().expireAfter(45L,TimeUnit.DAYS));
            ledgerUuid=db.listCollections(org.bson.BsonDocument.class).filter(eq("name","bien_nhan_xoa")).first()
                .getDocument("info").getBinary("uuid").asUuid().toString();
        }
        props.add("app.history.ledger-db",()->ledgerName);
        props.add("app.history.ledger-uuid",()->ledgerUuid);
        props.add("spring.data.mongodb.uri",fixture::uri);
    }
    @AfterAll static void finish() throws Exception { if(fixture!=null) fixture.stop(); }
    @Autowired JdbcClient sql;
    @Autowired MockMvc mvc;
    @Autowired MongoTemplate mongo;
    @Autowired LichSuTuVan_Store store;
    @Autowired NguoiDungDetails_Service users;
    @Autowired AiMetrics metrics;
    @Autowired jakarta.persistence.EntityManagerFactory entityManagerFactory;
    @org.springframework.test.context.bean.override.mockito.MockitoSpyBean com.beautyshop.service.TuVan_Service advice;
    @LocalServerPort int port;
    String pass;
    PhienNguoiDung a,b;
    @BeforeEach void accounts() {
        pass=UUID.randomUUID().toString();
        a=account("CUSTOMER"); b=account("CUSTOMER");
    }
    PhienNguoiDung account(String role) {
        String email=UUID.randomUUID()+"@example.invalid";
        sql.sql("INSERT INTO nguoi_dung(email,mat_khau_bam,ho_ten,vai_tro) VALUES(?,?,'Fixture',?)")
            .params(email,new BCryptPasswordEncoder().encode(pass),role).update();
        return (PhienNguoiDung)users.loadUserByUsername(email);
    }
    String key(PhienNguoiDung user,MockHttpSession session,String id) throws Exception {
        var r=mvc.perform(get("/chat").with(user(user)).session(session).param("cuoc",id))
            .andExpect(status().isOk()).andReturn();
        return (String)r.getModelAndView().getModel().get("historyKey");
    }
    String base="/account/chat-history";
    long calls() {return metrics.snapshot().rows().stream().skip(1).mapToLong(AiMetrics.Row::total).sum();}
    long published(long owner,String id) {return mongo.getCollection("luot_tu_van").countDocuments(and(scope(owner,id),exists("key")));}
    org.bson.conversions.Bson scope(long owner,String id){return and(eq("maNguoiDung",owner),eq("maCuoc",id));}
    @Test void ledgerConfigurationFailsClosedBeforeNamespaceWrites() {
        for (String name : List.of("", fixture.db)) {
            var invalid=new LichSuTuVan_Store(mongo,Clock.systemUTC(),name,ledgerUuid);
            assertThat(invalid.activationAllowed(true)).isFalse();
            assertThatThrownBy(()->invalid.create(a.getMaNguoiDung())).isInstanceOf(IllegalStateException.class);
        }
        var missingPin=new LichSuTuVan_Store(mongo,Clock.systemUTC(),ledgerName,"");
        assertThat(missingPin.activationAllowed(true)).isFalse();
        var wrong=new LichSuTuVan_Store(mongo,Clock.systemUTC(),ledgerName,UUID.randomUUID().toString());
        assertThatThrownBy(()->wrong.create(a.getMaNguoiDung())).isInstanceOf(IllegalStateException.class);
        String unused="missing_"+UUID.randomUUID().toString().replace("-","");
        var missing=new LichSuTuVan_Store(mongo,Clock.systemUTC(),unused,ledgerUuid);
        assertThatThrownBy(()->missing.clean(a.getMaNguoiDung())).isInstanceOf(IllegalStateException.class);
        assertThat(mongo.getMongoDatabaseFactory().getMongoDatabase(unused).listCollectionNames().first()).isNull();
        var incompatibleDb=mongo.getMongoDatabaseFactory().getMongoDatabase(unused);
        var incompatible=incompatibleDb.getCollection("bien_nhan_xoa");
        incompatible.createIndex(new Document("maNguoiDung",1).append("maCuoc",1),new com.mongodb.client.model.IndexOptions().unique(true));
        var ttlName=incompatible.createIndex(new Document("deletedAt",1),new com.mongodb.client.model.IndexOptions().expireAfter(7L,TimeUnit.DAYS));
        String pin=incompatibleDb.listCollections(org.bson.BsonDocument.class).filter(eq("name","bien_nhan_xoa")).first()
            .getDocument("info").getBinary("uuid").asUuid().toString();
        var incompatibleStore=new LichSuTuVan_Store(mongo,Clock.systemUTC(),unused,pin);
        assertThatThrownBy(()->incompatibleStore.create(a.getMaNguoiDung())).isInstanceOf(IllegalStateException.class);
        assertThat(incompatible.listIndexes().into(new java.util.ArrayList<>())).anyMatch(index->
            ttlName.equals(index.getString("name")) && ((Number)index.get("expireAfterSeconds")).longValue()==Duration.ofDays(7).toSeconds());
        assertThat(mongo.getCollection("cuoc_tu_van").countDocuments(eq("maNguoiDung",a.getMaNguoiDung()))).isZero();
    }
    @Test void topologyFlywayAndJpa() {
        var admin=mongo.getMongoDatabaseFactory().getMongoDatabase("admin");
        Document hello=admin.runCommand(new Document("hello",1));
        assertThat(hello.getBoolean("isWritablePrimary")).isTrue();
        assertThat(hello).doesNotContainKeys("setName","msg");
        assertThat(admin.runCommand(new Document("buildInfo",1)).getString("version")).isEqualTo("6.0.8");
        var versions = sql.sql("""
            SELECT version FROM flyway_schema_history
            WHERE success = 1 AND version IS NOT NULL ORDER BY installed_rank
            """).query(String.class).list();
        try (var migrations=Files.list(Path.of("src/main/resources/db/migration"))) {
            var expected=migrations.map(p->p.getFileName().toString())
                .filter(name->name.matches("V[0-9]+__.*[.]sql"))
                .mapToInt(name->Integer.parseInt(name.substring(1,name.indexOf("__"))))
                .sorted().mapToObj(Integer::toString).toList();
            assertThat(expected).contains("1","23","24","26","34");
            assertThat(versions).containsExactlyElementsOf(expected);
        } catch(java.io.IOException ex) {throw new java.io.UncheckedIOException(ex);}
        assertThat(entityManagerFactory.getProperties().get("hibernate.hbm2ddl.auto")).isEqualTo("validate");
    }
    @Test void ownerGuardProviderAndCsrf() throws Exception {
        long owner=a.getMaNguoiDung();
        String id=store.create(owner);
        var session=new MockHttpSession();
        String token=key(a,session,id);
        long before=calls();
        mvc.perform(post("/chat").with(user(a)).with(csrf()).session(session).param("cuoc",id).param("khoa",token)
            .param("cauHoi","OTP 123456")).andExpect(status().isOk());
        assertThat(published(owner,id)).isZero();
        assertThat(mongo.getCollection("cuoc_tu_van").countDocuments(and(scope(owner,id),exists("pending")))).isZero();
        assertThat(calls()).isEqualTo(before);
        mvc.perform(post("/chat").with(csrf()).param("cuoc",id).param("khoa",token).param("cauHoi","COD")).andExpect(status().isOk());
        assertThat(published(owner,id)).isZero();
        mvc.perform(get(base)).andExpect(status().is3xxRedirection());
        mvc.perform(get(base+"/"+id).with(user(account("ADMIN")))).andExpect(status().isForbidden());
        mvc.perform(post(base).with(user(a))).andExpect(status().isForbidden());
        mvc.perform(get(base+"/"+id).with(user(b))).andExpect(status().isNotFound());
        mvc.perform(post(base+"/"+id+"/delete").with(user(b)).with(csrf()).param("confirm","true")).andExpect(status().isNotFound());
        var bs=new MockHttpSession();
        mvc.perform(post("/chat").with(user(b)).with(csrf()).session(bs).param("cuoc",id)
            .param("khoa",key(b,bs,id)).param("cauHoi","COD")).andExpect(status().isOk());
        assertThat(published(owner,id)).isZero();
        mvc.perform(post(base+"/"+id+"/delete").with(user(a)).param("confirm","true")).andExpect(status().isForbidden());
        for(int i=0;i<2;i++) mvc.perform(post("/chat").with(user(a)).with(csrf()).session(session)
            .param("cuoc",id).param("khoa",token).param("cauHoi","COD")).andExpect(status().isOk());
        assertThat(published(owner,id)).isOne();
        before=calls();
        mvc.perform(get(base).with(user(a))).andExpect(content().string(containsString(id)));
        mvc.perform(get(base).with(user(b))).andExpect(content().string(not(containsString(id))));
        mvc.perform(get(base+"/"+id).with(user(a))).andExpect(content().string(containsString("COD")))
            .andExpect(header().string("Cache-Control",containsString("no-store")));
        assertThat(calls()).isEqualTo(before);
    }
    @Test void validationAccessAndOutputBoundaries() throws Exception {
        String id=store.create(a.getMaNguoiDung());
        var scope=scope(a.getMaNguoiDung(),id);
        var session=new MockHttpSession();
        String token=key(a,session,id);
        long before=calls();
        mvc.perform(post("/chat").with(user(a)).with(csrf()).session(session).param("cuoc",id).param("khoa",token)
            .param("cauHoi","X".repeat(501))).andExpect(model().attributeHasFieldErrors("form","cauHoi"));
        for(int i=0;i<6;i++) mvc.perform(post("/chat").with(user(a)).with(csrf()).session(session)
            .param("cuoc",id).param("khoa",token).param("cauHoi","OTP 123456")).andExpect(status().isOk());
        mvc.perform(post("/chat").with(user(a)).with(csrf()).session(session)
            .param("cuoc",id).param("khoa",token).param("cauHoi","COD")).andExpect(status().isTooManyRequests());
        assertThat(mongo.getCollection("luot_tu_van").countDocuments(and(scope,exists("key")))).isZero();
        assertThat(calls()).isEqualTo(before);
        assertThat(store.append(a.getMaNguoiDung(),id,UUID.randomUUID(),"Riêng",Instant.now(),"FAQ",Instant.now())).isEqualTo(SAVED);
        mongo.getCollection("luot_tu_van").updateOne(and(scope,eq("seq",1)),set("a.text","<em>MARKER_PRIVATE</em>"));
        mvc.perform(get(base+"/"+id).with(user(a))).andExpect(content().string(containsString("&lt;em&gt;MARKER_PRIVATE")))
            .andExpect(content().string(not(containsString("<em>MARKER_PRIVATE"))));
        mvc.perform(get("/admin/ai").with(user(account("ADMIN")))).andExpect(status().isOk())
            .andExpect(content().string(containsString("Dọn lịch sử"))).andExpect(content().string(not(containsString("MARKER_PRIVATE"))));
        mvc.perform(get(base+"/"+id).with(user("mixed").roles("CUSTOMER","ADMIN"))).andExpect(status().isForbidden());
    }

    @Test void listCursorSurvivesInsertAndDelete() {
        long owner=a.getMaNguoiDung();
        var original=new java.util.ArrayList<String>();
        for(int i=0;i<12;i++) {
            String id=store.create(owner);
            assertThat(store.append(owner,id,UUID.randomUUID(),"Q",Instant.now(),"A",Instant.now())).isEqualTo(SAVED);
            original.add(id);
        }
        var first=store.list(owner,null);
        assertThat(first.rows()).hasSize(10);
        String newer=store.create(owner);
        store.append(owner,newer,UUID.randomUUID(),"Q",Instant.now(),"A",Instant.now());
        assertThat(store.delete(owner,original.getFirst())).isTrue();
        var rest=store.list(owner,first.next());
        assertThat(rest.rows()).extracting(LichSuTuVan_Store.Cuoc::id).containsExactly(original.get(1));
        assertThat(rest.next()).isNull();
    }

    @Test void permissionRotationAndDisabledWriter() throws Exception {
        var off=new com.beautyshop.service.LichSuTuVan_Service(store,false);
        assertThat(off.customer(a)).isFalse();
        assertThatThrownBy(()->off.create(a)).isInstanceOf(org.springframework.security.access.AccessDeniedException.class);
        String id=store.create(a.getMaNguoiDung());
        assertThat(store.append(a.getMaNguoiDung(),id,UUID.randomUUID(),"Marker riêng",Instant.now(),"FAQ",Instant.now())).isEqualTo(SAVED);
        String email=UUID.randomUUID()+"@example.invalid";
        sql.sql("update nguoi_dung set email=? where ma_nguoi_dung=?").params(email,a.getMaNguoiDung()).update();
        var renamed=(PhienNguoiDung)users.loadUserByUsername(email);
        org.mockito.Mockito.clearInvocations(advice);
        mvc.perform(get(base+"/"+id).with(user(renamed))).andExpect(content().string(containsString("Marker riêng")));
        org.mockito.Mockito.verifyNoInteractions(advice);
        mvc.perform(post("/chat").with(user(renamed)).with(csrf()).param("cauHoi","COD")).andExpect(status().isOk());
        org.mockito.Mockito.verify(advice).hoi("COD");
        sql.sql("update nguoi_dung set phien_ban_xac_thuc=phien_ban_xac_thuc+1 where ma_nguoi_dung=?").param(a.getMaNguoiDung()).update();
        mvc.perform(get(base+"/"+id).with(user(renamed))).andExpect(status().is3xxRedirection());
    }

    @Test void concurrentReplayAndDeletion() throws Exception {
        long owner=a.getMaNguoiDung();String id=store.create(owner); UUID key=UUID.randomUUID();
        var other=new LichSuTuVan_Store(mongo,Clock.systemUTC(),ledgerName,ledgerUuid);
        var gate=new CyclicBarrier(2);
        try(var pool=Executors.newVirtualThreadPerTaskExecutor()) {
            Callable<LichSuTuVan_Store.KetQua> first=()->{gate.await();return store.append(owner,id,key,"COD",Instant.now(),"FAQ",Instant.now());};
            var f=pool.submit(first);
            var g=pool.submit(()->{gate.await();return other.append(owner,id,key,"COD",Instant.now(),"FAQ",Instant.now());});
            assertThat(List.of(f.get(),g.get())).allMatch(v->v==SAVED || v==REPLAY);
            assertThat(published(owner,id)).isOne();
            assertThat(store.append(owner,id,key,"Khác",Instant.now(),"FAQ",Instant.now())).isEqualTo(CONFLICT);
            var h=pool.submit(()->{gate.await();return other.append(owner,id,UUID.randomUUID(),"Hỏi",Instant.now(),"Đáp",Instant.now());});
            gate.await(); assertThat(store.delete(owner,id)).isTrue(); h.get();
        }
        assertThat(store.detail(owner,id,33)).isNull();
        store.clean(owner);
        assertThat(store.append(owner,id,key,"COD",Instant.now(),"FAQ",Instant.now())).isEqualTo(UNAVAILABLE);
        assertThat(mongo.getCollection("luot_tu_van").countDocuments(scope(owner,id))).isZero();
        assertThat(store.delete(owner,id)).isTrue();
    }
    @Test void stalledPublisherCannotResurrectDeletedConversation() {
        long owner=a.getMaNguoiDung();
        String id=store.create(owner);
        var k=scope(owner,id);
        Instant at=Instant.now();
        var m=new Document("text","Fixture").append("at",java.util.Date.from(at)).append("end",java.util.Date.from(at.plus(Duration.ofDays(90))));
        var pending=new Document("key",UUID.randomUUID().toString()).append("seq",1).append("q",m).append("a",m);
        var heads=mongo.getCollection("cuoc_tu_van");
        heads.updateOne(k,combine(set("pending",pending),inc("version",1)));
        Document reserved=heads.find(k).first();
        assertThat(store.delete(owner,id)).isTrue();
        Boolean published=org.springframework.test.util.ReflectionTestUtils.invokeMethod(store,"publish",k,reserved);
        assertThat(published).isFalse();
        assertThat(store.detail(owner,id,33)).isNull();
        store.clean(owner);
        Boolean retried=org.springframework.test.util.ReflectionTestUtils.invokeMethod(store,"publish",k,reserved);
        assertThat(retried).isFalse();
        assertThat(mongo.getCollection("luot_tu_van").countDocuments(k)).isZero();
    }
    @Test void repairDerivedMetadataAndReportLateDeletion() {
        long owner=a.getMaNguoiDung();
        String id=store.create(owner);
        assertThat(store.append(owner,id,UUID.randomUUID(),"COD",Instant.now(),"FAQ",Instant.now())).isEqualTo(SAVED);
        mongo.getCollection("cuoc_tu_van").updateOne(scope(owner,id),set("maxEnd",new java.util.Date(0)));
        assertThat(store.list(owner,null).rows()).isEmpty();
        store.clean(owner);
        assertThat(store.list(owner,null).rows()).hasSize(1);
        assertThat(store.delete(owner,id)).isTrue();
        mongo.getCollection("cuoc_tu_van").updateOne(scope(owner,id),set("workAt",java.util.Date.from(Instant.now().minus(Duration.ofHours(25)))));
        var writesOff=new com.beautyshop.service.LichSuTuVan_Service(store,false);
        assertThat(writesOff.customer(a)).isFalse();
        var worker=new com.beautyshop.service.DonLichSuTuVan_Job(sql,store,true);
        worker.run();
        assertThat(worker.stats().oldestSeconds()).isGreaterThanOrEqualTo(86400);
        assertThat(worker.stats().errors()).isZero();
        assertThat(worker.stats().completedScan()).isNotNull();
        assertThat(mongo.getCollection("luot_tu_van").countDocuments(scope(owner,id))).isZero();
        worker.run();
        assertThat(worker.stats().backlog()).isZero();
    }
    @Test void boundsCursorAndExpiry() throws Exception {
        long owner=a.getMaNguoiDung();String id=store.create(owner);
        Instant t=Instant.now().truncatedTo(java.time.temporal.ChronoUnit.MILLIS);
        var fixed=new LichSuTuVan_Store(mongo,Clock.fixed(t,ZoneOffset.UTC),ledgerName,ledgerUuid);
        for(int i=0;i<32;i++) assertThat(fixed.append(owner,id,UUID.randomUUID(),"Q".repeat(500),t.minusSeconds(1),"A".repeat(4096),t)).isEqualTo(SAVED);
        assertThat(fixed.append(owner,id,UUID.randomUUID(),"Q",t,"A",t)).isEqualTo(FULL);
        assertThat(fixed.append(owner,id,UUID.randomUUID(),"Q".repeat(501),t,"A",t)).isEqualTo(UNAVAILABLE);
        assertThat(fixed.append(owner,id,UUID.randomUUID(),"Q",t,"A".repeat(4097),t)).isEqualTo(UNAVAILABLE);
        var session=new MockHttpSession();
        var result=mvc.perform(get(base+"/"+id).with(user(a)).session(session)).andExpect(status().isOk()).andReturn();
        String cursor=(String)result.getModelAndView().getModel().get("next");
        mvc.perform(get(base+"/"+id).with(user(a)).session(session).param("cursor",cursor))
            .andExpect(content().string(containsString("Lượt 22"))).andExpect(content().string(not(containsString("Lượt 23"))));
        mvc.perform(get(base+"/"+id).with(user(b)).session(session).param("cursor",cursor)).andExpect(status().isBadRequest());
        var edge=new LichSuTuVan_Store(mongo,Clock.fixed(t.plus(Duration.ofDays(90)).minusSeconds(1),ZoneOffset.UTC),ledgerName,ledgerUuid);
        assertThat(edge.detail(owner,id,33).rows()).allMatch(row->row.question()==null && row.answer()!=null);
        edge.clean(owner);
        assertThat(mongo.getCollection("luot_tu_van").countDocuments(and(scope(owner,id),exists("q")))).isZero();
        var expired=new LichSuTuVan_Store(mongo,Clock.fixed(t.plus(Duration.ofDays(90)),ZoneOffset.UTC),ledgerName,ledgerUuid);
        assertThat(expired.list(owner,null).rows()).isEmpty();
        assertThat(expired.detail(owner,id,33).rows()).isEmpty();
        expired.clean(owner); expired.clean(owner);
        assertThat(mongo.getCollection("cuoc_tu_van").countDocuments(scope(owner,id))).isZero();
    }
    @Test void crashAfterSlotAndRecover() throws Exception {
        long owner=a.getMaNguoiDung(); String id=store.create(owner);
        UUID token=UUID.randomUUID();Instant at=Instant.now();
        var q=new Document("text","COD").append("at",java.util.Date.from(at)).append("end",java.util.Date.from(at.plus(Duration.ofDays(90))));
        var pending=new Document("key",token.toString()).append("seq",1).append("q",q).append("a",q);
        mongo.getCollection("cuoc_tu_van").withWriteConcern(com.mongodb.WriteConcern.JOURNALED)
            .updateOne(scope(owner,id),combine(set("pending",pending),inc("version",1)));
        mongo.getCollection("luot_tu_van").withWriteConcern(com.mongodb.WriteConcern.JOURNALED)
            .updateOne(and(scope(owner,id),eq("seq",1)),combine(set("q",q),set("a",q),set("key",token.toString())));
        assertThat(store.detail(owner,id,33).rows()).isEmpty();
        var s=new MockHttpSession();String k=key(a,s,id);
        fixture.stop();
        try {
            mvc.perform(post("/chat").with(user(a)).with(csrf()).session(s).param("cuoc",id).param("khoa",k).param("cauHoi","COD"))
                .andExpect(status().isOk()).andExpect(model().attributeExists("traLoi","historyNotice"));
            runBrowser("offline");
        } finally {fixture.start();}
        assertThat(store.append(owner,id,token,"COD",at,"COD",Instant.now())).isEqualTo(REPLAY);
        assertThat(store.detail(owner,id,33).rows()).hasSize(1);
    }
    void runBrowser(String mode) throws Exception {
        var env=new java.util.HashMap<>(Map.of("FIXTURE_USER",a.getUsername(),"FIXTURE_PASS",pass));
        if("online".equals(mode)) {
            String chat=store.create(b.getMaNguoiDung());
            for(int i=0;i<12;i++) assertThat(store.append(b.getMaNguoiDung(),chat,UUID.randomUUID(),"Hỏi",Instant.now(),"Đáp",Instant.now())).isEqualTo(SAVED);
            env.put("PAGER_USER",b.getUsername());
            env.put("PAGER_CONVERSATION",chat);
        }
        String output=fixture.command(env,
            "node","docs/qa/AI-HISTORY/browser.cjs","http://127.0.0.1:"+port,mode);
        assertThat(output).contains("[AI-HISTORY WebKit] PASS "+mode);
        System.out.println("[AI-HISTORY WebKit] PASS "+mode);
    }
    @Test void webKitHistory() throws Exception { runBrowser("online"); }
    @Test void restoreDeletedAndExpired() throws Exception {
        long owner=a.getMaNguoiDung();
        String deleted=store.create(owner),expired=store.create(owner),kept=store.create(owner);
        for(String id:List.of(deleted,expired,kept)) assertThat(store.append(owner,id,UUID.randomUUID(),"Q",Instant.now(),"A",Instant.now())).isEqualTo(SAVED);
        var past=Instant.now().minus(Duration.ofDays(91));
        for(String side:List.of("q","a")) mongo.getCollection("luot_tu_van").updateOne(and(scope(owner,expired),eq("seq",1)),
            combine(set(side+".at",java.util.Date.from(past)),set(side+".end",java.util.Date.from(past.plus(Duration.ofDays(90))))));
        Path dir=Files.createDirectory(fixture.dir.resolve("snapshot"));
        Instant snapshot=Instant.now();
        // Only this synthetic owner is exported; other test methods share the database.
        String filter="{\"maNguoiDung\":{\"$numberLong\":\""+owner+"\"}}";
        Path query=fixture.dir.resolve("scope.json");Files.writeString(query,filter);
        for(String col:List.of("cuoc_tu_van","luot_tu_van"))
            fixture.command(Map.of(),"mongodump.exe","--uri",fixture.uri(),"--collection",col,"--queryFile",query.toString(),"--out",dir.toString());
        fixture.command(Map.of(),"python","scripts/ai-history/backup-manifest.py","seal",dir.toString(),fixture.db,
            "--snapshot-utc",snapshot.toString());
        assertThat(fixture.command(Map.of(),"python","scripts/ai-history/backup-manifest.py","verify",dir.toString(),fixture.db))
            .contains("verify OK");
        assertThat(store.delete(owner,deleted)).isTrue();
        String restored="ah_restore_"+UUID.randomUUID().toString().replace("-","");
        fixture.command(Map.of(),"mongorestore.exe","--host","127.0.0.1","--port",String.valueOf(fixture.port),
            "--nsFrom",fixture.db+".*","--nsTo",restored+".*",dir.toString());
        String ledger=ledgerName;
        var manifest=new Document("schema",1).append("restoreDb",restored).append("ledgerDb",ledger).append("ledgerUuid",ledgerUuid)
            .append("snapshotUtc",snapshot.toString()).append("ledgerVerifiedUtc",Instant.now().toString())
            .append("writesFenced",true).append("ownerIds",List.of(String.valueOf(owner)));
        Path path=fixture.dir.resolve("manifest.json");Files.writeString(path,manifest.toJson());
        try(var client=MongoClients.create(fixture.uri())) {
            var restoredMongo=new MongoTemplate(client,restored);
            assertThat(restoredMongo.getCollection("luot_tu_van").countDocuments(and(scope(owner,deleted),exists("q")))).isOne();
            String wrongPin=UUID.randomUUID().toString();
            Path wrongManifest=fixture.dir.resolve("wrong-ledger.json");
            Files.writeString(wrongManifest,new Document(manifest).append("ledgerUuid",wrongPin).toJson());
            assertThatThrownBy(()->fixture.command(Map.of("HISTORY_RESTORE_DB",restored,"HISTORY_LEDGER_DB",ledger,
                "HISTORY_LEDGER_UUID",wrongPin,"HISTORY_RESTORE_MANIFEST",wrongManifest.toString()),"mongosh.exe",fixture.uri(),
                "--quiet","--norc","--file","scripts/ai-history/reconcile-restore.js")).isInstanceOf(IllegalStateException.class);
            assertThat(restoredMongo.getCollection("luot_tu_van").countDocuments(and(scope(owner,deleted),exists("q")))).isOne();
            for(int i=0;i<2;i++) assertThat(fixture.command(Map.of("HISTORY_RESTORE_DB",restored,"HISTORY_LEDGER_DB",ledger,
                "HISTORY_LEDGER_UUID",ledgerUuid,"HISTORY_RESTORE_MANIFEST",path.toString()),"mongosh.exe",fixture.uri(),"--quiet","--norc","--file",
                "scripts/ai-history/reconcile-restore.js")).contains("reconciliation complete");
            var checked=new LichSuTuVan_Store(restoredMongo,Clock.systemUTC(),ledger,ledgerUuid);
            assertThat(checked.detail(owner,deleted,33)).isNull();
            assertThat(checked.append(owner,deleted,UUID.randomUUID(),"Q",Instant.now(),"A",Instant.now())).isEqualTo(UNAVAILABLE);
            assertThat(checked.detail(owner,expired,33)).isNull();
            assertThat(checked.detail(owner,kept,33).rows()).hasSize(1);
        }
    }
}
