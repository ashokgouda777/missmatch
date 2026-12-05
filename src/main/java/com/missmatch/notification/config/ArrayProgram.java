package com.missmatch.notification.config;

public class ArrayProgram {

    public static  void main(String[] args){

        int[] arry={2,1,5,1,3,2};
        int k=3;
        int sum=0;

        for(int i=0;i<k;i++){
            sum=arry[i];
        }

        int maxsum=sum;
        for(int i=k;i<args.length;i++){
            sum=sum+arry[i]-arry[i-k];
            maxsum=Math.max(maxsum,sum);
        }
        System.out.println("maximun sum= "+ maxsum);
    }
}
