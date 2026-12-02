package com.beautyshop.ai;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.openai.client.okhttp.OpenAIOkHttpClient;
import com.sun.net.httpserver.HttpServer;
import java.net.InetSocketAddress;
import java.util.*;
import java.util.concurrent.atomic.AtomicReference;
import org.junit.jupiter.api.Test;
import static org.assertj.core.api.Assertions.*;

class OpenAiShoppingAdvisorTest {
    @Test void validatesToolsAndStructuredResponseOverLoopback() throws Exception {
        var json=new ObjectMapper();
        var stage=new AtomicReference<>("valid");
        var requests=new java.util.concurrent.CopyOnWriteArrayList<com.fasterxml.jackson.databind.JsonNode>();
        var server=HttpServer.create(new InetSocketAddress("127.0.0.1",0),0);
        server.createContext("/v1/responses",exchange->{
            var body=json.readTree(exchange.getRequestBody());
            requests.add(body);
            Object item;
            if(body.has("tools")){
                String sku=stage.get().equals("badSku")?"INVENTED":"DEMO-002";
                item=Map.of("type","function_call","call_id","call_qa","name",
                    stage.get().equals("badTool")?"unknown":"getPriceAndStock","arguments",json.writeValueAsString(Map.of("skus",List.of(sku))));
            }else{
                String answer=json.writeValueAsString(Map.of("answer","Đã đối chiếu.","intent",stage.get().equals("badType")?42:"price",
                    "products",List.of(Map.of("sku","DEMO-002","reason","Giá hiện tại","source","/products/demo-r002")),
                    "missing",List.of(),"followUp",""));
                item=Map.of("type","message","role","assistant","content",List.of(Map.of("type","output_text",
                    "text",stage.get().equals("badJson")?"{":answer)));
            }
            var output=new ArrayList<Object>();
            output.add(item);
            if(stage.get().equals("refusal")) output.add(Map.of("type","message","role","assistant","content",
                List.of(Map.of("type","refusal","refusal","fixture"))));
            byte[] bytes=json.writeValueAsBytes(Map.of("status","completed","output",output));
            exchange.getResponseHeaders().set("Content-Type","application/json");
            exchange.sendResponseHeaders(200,bytes.length);
            try(var out=exchange.getResponseBody()){out.write(bytes);}
        });
        server.start();
        try{
            var client=OpenAIOkHttpClient.builder().apiKey("fixture").baseUrl("http://127.0.0.1:"+server.getAddress().getPort()+"/v1").maxRetries(0).build();
            var adapter=OpenAiRag_Config.provider(client,"gpt-6-luna","text-embedding-3-small",800).advisor();
            var reply=adapter.select("Giá DEMO-002?",List.of("DEMO-002"),(name,skus)->{
                assertThat(name).isEqualTo("getPriceAndStock");assertThat(skus).containsExactly("DEMO-002");
                return Map.of("sku","DEMO-002","vnd",395000,"productUrl","/products/demo-r002");
            });
            assertThat(reply.products()).extracting(ShoppingAdvisor.Choice::sku).containsExactly("DEMO-002");
            assertThat(requests.getFirst().get("tools")).hasSize(6);
            assertThat(requests.getLast().at("/text/format/strict").asBoolean()).isTrue();
            assertThat(requests.getLast().get("input").toString()).contains("function_call_output","395000");
            assertThat(requests).allMatch(r->!r.get("store").asBoolean());
            for(String error:List.of("badTool","badSku","badJson","badType","refusal")){
                stage.set(error);
                assertThatThrownBy(()->adapter.select("Giá?",List.of("DEMO-002"),(name,skus)->Map.of("sku","DEMO-002","productUrl","/products/demo-r002")))
                    .isInstanceOf(IllegalArgumentException.class);
            }
        }finally{server.stop(0);}
    }
}
