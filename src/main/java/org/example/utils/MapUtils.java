package org.example.utils;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class MapUtils {
    private MapUtils(){}

    public static Map<String, Integer> prepareMapStringInt(List<String> stringList, List<Integer> integerlist){
        Map<String, Integer> map = new HashMap<>();
        for(int i = 0; i < Math.min(stringList.size(), integerlist.size()); i++){
            map.put(stringList.get(i), integerlist.get(i));
        }
        return map;
    }
}
