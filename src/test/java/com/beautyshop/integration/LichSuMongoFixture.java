package com.beautyshop.integration;

import java.net.InetAddress;
import java.net.ServerSocket;
import java.net.Socket;
import java.nio.file.Files;
import java.nio.file.Path;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

final class LichSuMongoFixture {
    final Path dir;
    final String db="ah_"+UUID.randomUUID().toString().replace("-","");
    final int port;
    private Process mongo;
    LichSuMongoFixture() throws Exception {
        dir=Files.createDirectories(Path.of("target","history-it-"+UUID.randomUUID()).toAbsolutePath());
        Files.createDirectory(dir.resolve("db"));
        try(var socket=new ServerSocket(0,1,InetAddress.getByName("127.0.0.1"))) { port=socket.getLocalPort(); }
        start();
    }
    String uri() { return "mongodb://127.0.0.1:"+port+"/"+db+"?directConnection=true&retryWrites=false"; }
    void start() throws Exception {
        mongo=new ProcessBuilder("mongod.exe","--dbpath",dir.resolve("db").toString(),"--port",String.valueOf(port),
            "--bind_ip","127.0.0.1","--wiredTigerCacheSizeGB","0.25","--logappend","--logpath",dir.resolve("mongod.log").toString())
            .redirectErrorStream(true).redirectOutput(dir.resolve("process.log").toFile()).start();
        for(int i=0;i<120;i++) {
            if(!mongo.isAlive()) throw new IllegalStateException("Mongo fixture failed to start");
            try(var probe=new Socket("127.0.0.1",port)) { return; }
            catch(java.io.IOException wait) { Thread.sleep(100); }
        }
        stop(); throw new IllegalStateException("Mongo fixture timeout");
    }
    void stop() throws Exception {
        if(mongo!=null && mongo.isAlive()) {
            mongo.destroyForcibly();
            if(!mongo.waitFor(15,TimeUnit.SECONDS)) throw new IllegalStateException("Mongo fixture still running");
        }
    }
    String command(Map<String,String> env,String... args) throws Exception {
        var log=dir.resolve("child-"+UUID.randomUUID()+".txt");
        var builder=new ProcessBuilder(args).redirectErrorStream(true).redirectOutput(log.toFile());
        builder.environment().putAll(env);
        if (args[0].equals("mongosh.exe")) {
            for(String name : new String[]{"APPDATA","LOCALAPPDATA","USERPROFILE","HOME","TMP","TEMP"})
                builder.environment().put(name,dir.toString());
            builder.environment().put("MONGOSH_DISABLE_TELEMETRY","1");
        }
        var p=builder.start();
        try {
            if(!p.waitFor(90,TimeUnit.SECONDS) || p.exitValue()!=0)
                throw new IllegalStateException("Failed fixture command. Inspect "+log.getFileName());
            return Files.readString(log);
        } finally { if(p.isAlive()) p.destroyForcibly(); }
    }
}
