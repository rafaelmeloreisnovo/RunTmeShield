/* Test-only oracle; java.time is not used by the production core. */
import java.time.LocalDate;
public final class Boundary {
 static void require(boolean b){if(!b)throw new AssertionError();}
 public static void main(String[] args){
  LocalDate d=LocalDate.of(1,1,1);long days=0;
  for(;;){require(Shield.epochDay(d.getYear(),d.getMonthValue(),d.getDayOfMonth())==d.toEpochDay());days++;if(d.getYear()==9999&&d.getMonthValue()==12&&d.getDayOfMonth()==31)break;d=d.plusDays(1);}
  require(Shield.epochDay(0,1,1)==Long.MIN_VALUE);require(Shield.epochDay(10000,1,1)==Long.MIN_VALUE);
  require(Shield.epochDay(2000,0,1)==Long.MIN_VALUE);require(Shield.epochDay(2000,13,1)==Long.MIN_VALUE);
  require(Shield.epochDay(2000,1,0)==Long.MIN_VALUE);require(Shield.epochDay(1900,2,29)==Long.MIN_VALUE);
  Shield q=new Shield();byte[] b=new byte[64];b[0]=82;b[1]=84;b[2]=83;b[3]=49;
  require(q.push(null)==-1&&q.push(new byte[63])==-1&&q.pop(new byte[65])==-1&&q.pop(b)==1);
  require(Shield.valid(b));for(int i=48;i<64;i++){b[i]=1;require(!Shield.valid(b));b[i]=0;}
  for(int i=15;i<48;i+=8){b[i]=(byte)128;require(!Shield.valid(b));b[i]=0;}
  b[4]=5;require(!Shield.valid(b));b[4]=0;b[5]=1;require(!Shield.valid(b));b[5]=0;b[6]=1;require(!Shield.valid(b));b[6]=0;
  for(int i=0;i<63;i++)require(q.push(b)==0);require(q.push(b)==1&&q.dropped()==1);
  for(int i=0;i<63;i++)require(q.pop(b)==0);require(q.pop(b)==1&&q.count()==0);
  System.out.println("PASS_SCOPED exhaustive_calendar_days="+days+" boundary_groups=7");
 }
}
