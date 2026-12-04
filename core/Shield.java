/* RunTmeShield V1: original offline, single-owner reference. */
public final class Shield {
 private final byte[] slab=new byte[4096];
 private int head,count;
 private long dropped;
 public long dropped(){return dropped;}
 public int count(){return count;}
 static long get(byte[] p,int at){long v=0;for(int i=0;i<8;i++)v|=(long)(p[at+i]&255)<<(8*i);return v;}
 public static boolean valid(byte[] p){
  if(p==null||p.length!=64||p[0]!=82||p[1]!=84||p[2]!=83||p[3]!=49||(p[4]&255)>4||(p[5]&255)>1||p[6]!=0||p[7]!=0)return false;
  for(int i=8;i<48;i+=8)if(get(p,i)<0)return false;
  for(int i=48;i<64;i++)if(p[i]!=0)return false;
  if(p[5]==1)return p[4]==1&&get(p,24)>0&&get(p,40)>0&&get(p,32)<=get(p,40);
  return get(p,24)==0&&get(p,32)==0&&get(p,40)==0;
 }
 public int push(byte[] p){
  if(!valid(p))return -1;
  if(count==63){if(dropped<9223372036854775807L)dropped++;return 1;}
  int at=(head+count)%63;for(int i=0;i<64;i++)slab[64+at*64+i]=p[i];count++;return 0;
 }
 public int pop(byte[] p){
  if(p==null||p.length!=64)return -1;
  if(count==0)return 1;
  for(int i=0;i<64;i++){p[i]=slab[64+head*64+i];slab[64+head*64+i]=0;}
  head=(head+1)%63;count--;return 0;
 }
 /* Gregorian UTC epoch day, years 1..9999; invalid date returns Long.MIN_VALUE. */
 public static long epochDay(int y,int m,int d){
  if(y<1||y>9999||m<1||m>12||d<1)return -9223372036854775808L;
  boolean leap=y%4==0&&(y%100!=0||y%400==0);
  int max=m==2?(leap?29:28):(m==4||m==6||m==9||m==11?30:31);
  if(d>max)return -9223372036854775808L;
  long a=y-1;long days=365*a+a/4-a/100+a/400;
  for(int i=1;i<m;i++)days+=i==2?(leap?29:28):(i==4||i==6||i==9||i==11?30:31);
  return days+d-1-719162;
 }
}
