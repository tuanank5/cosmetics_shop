package com.beautyshop.ai;

import java.util.List;
import java.util.function.BiFunction;

@FunctionalInterface
public interface ShoppingAdvisor {
    record Choice(String sku,String reason,String source) {}
    record Reply(String answer,String intent,List<Choice> products,List<String> missing,String followUp) {}
    Reply select(String question,List<String> allowed,BiFunction<String,List<String>,Object> read);
}
