package de.ovgu.cse.montecarlosimulator.utils;

import java.util.ArrayList;
import java.util.List;

public class CartesianProduct {
    public static <T> ArrayList<ArrayList<T>> makeCartesianProduct(List<ArrayList<T>> lists) {
       ArrayList<ArrayList<T>> resultLists = new ArrayList<>();
        if (lists.size() == 0) {
            resultLists.add(new ArrayList<T>());
            return resultLists;
        } else {
            ArrayList<T> firstList = lists.get(0);
            ArrayList<ArrayList<T>> remainingLists = makeCartesianProduct( lists.subList(1, lists.size()));
            for (T condition : firstList) {
                for (List<T> remainingList : remainingLists) {
                    ArrayList<T> resultList = new ArrayList<T>();
                    resultList.add(condition);
                    resultList.addAll(remainingList);
                    resultLists.add(resultList);
                }
            }
        }
        return resultLists;
    }
}
