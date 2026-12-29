package io.github.sungpil987.minerpg.inventory;

import java.util.*;

/** Pure bounded planner. No mutations of input entries or original inventory. */
public final class InventoryPlan {
    public enum Mode { CATEGORY, NAME, RARITY, COUNT }
    public record Entry<T>(T value, String key, int category, int rarity, int count, int limit, boolean mergeable) {
        public Entry {
            Objects.requireNonNull(value); Objects.requireNonNull(key);
            if(count<=0 || limit<=0) throw new IllegalArgumentException("Invalid stack");
        }
        Entry<T> withCount(int n){return new Entry<>(value,key,category,rarity,n,limit,mergeable);}
    }
    private InventoryPlan(){}
    public static <T> List<Entry<T>> plan(List<Entry<T>> input,Mode mode){
        if(input.size()>27) throw new IllegalArgumentException("Main inventory only");
        List<Entry<T>> result=new ArrayList<>();
        for(Entry<T> entry:input){
            int remaining=entry.count();
            if(entry.mergeable() && entry.count()<=entry.limit()){
                for(int i=0;i<result.size()&&remaining>0;i++){
                    Entry<T> previous=result.get(i);
                    if(!previous.mergeable() || !previous.key().equals(entry.key()) || previous.limit()!=entry.limit()) continue;
                    int moved=Math.min(remaining,Math.max(0,previous.limit()-previous.count()));
                    if(moved>0){result.set(i,previous.withCount(previous.count()+moved));remaining-=moved;}
                }
            }
            if(remaining>0)result.add(entry.withCount(remaining));
        }
        Comparator<Entry<T>> byName=Comparator.comparing(Entry<T>::key);
        Comparator<Entry<T>> comparator=switch(mode){
            case CATEGORY -> Comparator.comparingInt(Entry<T>::category).thenComparing(byName);
            case NAME -> byName;
            case RARITY -> Comparator.comparingInt(Entry<T>::rarity).reversed().thenComparing(byName);
            case COUNT -> Comparator.comparingInt(Entry<T>::count).reversed().thenComparing(byName);
        };
        result.sort(comparator);
        return List.copyOf(result);
    }
}
