package io.github.sungpil987.minerpg.storage;

/** Main-thread cache; reset on open, refresh, and disconnect. */
public final class ClientWarehouse {
    private static WarehouseSnapshot latest;
    private ClientWarehouse(){}
    public static WarehouseSnapshot get(){return latest;}
    public static void accept(WarehouseSnapshot value){latest=value;}
    public static void clear(){latest=null;}
}
