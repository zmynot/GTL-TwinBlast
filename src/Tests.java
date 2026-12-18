package twinblast;
public class Tests {
 public static void main(String[] args){
  for(int i=0;i<=20;i++)assert Balance.lanes(i)==(8<<i);
  assert Balance.maxByPower(128,120,0)==2 && Balance.maxByPower(512,120,0)==8;
  assert Balance.maxByPower(2048,120,1)==16;
  assert Balance.power(120,8)==480 && Balance.power(120,2)==120 && Balance.power(120,1)==120;
  assert Balance.oxygen(442)==221 && Balance.oxygen(1)==1;
  assert Balance.ticks(884)==442 && Balance.ticks(1)==1;
  System.out.println("Balance tests OK");
 }
}