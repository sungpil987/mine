package io.github.sungpil987.minerpg.storage;
/** One destination slot per transaction; reject rather than silently move a partial amount. */
public final class TransferMath {
    private TransferMath(){}
    public static boolean fits(int source,int destination,int amount,int limit,boolean canSplit,boolean canMerge){
        return source>0&&destination>=0&&amount>0&&amount<=source&&limit>0&&destination<=limit
            &&amount<=limit-destination&&(amount==source||canSplit)&&(destination==0||canMerge);
    }
}
