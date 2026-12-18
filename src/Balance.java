package twinblast;
final class Balance {
 // GT tier 0 corresponds to the first coil grade.
 static int lanes(int tier){return 1 << (3+Math.min(27,Math.max(0,tier)));}
 static long oxygen(int ticks){return (ticks+1L)/2;}
 static int ticks(int base){return (int)((base+1L)/2);}
 static long power(long raw,int lanes){return raw*((lanes+1L)/2);}
 static int maxByPower(long limit,long raw,int tier){
   return (int)Math.min(lanes(tier),2L*Math.min(Integer.MAX_VALUE,limit/raw));
 }
}