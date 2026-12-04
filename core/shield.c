/* RunTmeShield V1: original offline, single-owner core. No external code. */
#include <stdint.h>
#include <stddef.h>
#define N 63u
#define R 64u
#define MAX INT64_MAX
/* Wire: RTS1, kind 0..4, presence 0/1, bytes 6..7 zero;
 * LE u63 sequence,time,requested,free,limit at offsets 8,16,24,32,40;
 * bytes 48..63 zero. Kind 1=Java OOM; 2=LMKD; 3=ANR; 4=other; 0=unknown.
 * Presence=1 only for OOM; absence fields must be zero. */
typedef struct { uint8_t slab[4096]; uint32_t head,count; uint64_t dropped; } rts;
static uint64_t get(const uint8_t *p){uint64_t v=0; for(unsigned i=0;i<8;i++)v|=(uint64_t)p[i]<<(8*i);return v;}
int rts_valid(const uint8_t *p,size_t n){
 if(!p||n!=R||p[0]!=82||p[1]!=84||p[2]!=83||p[3]!=49||p[4]>4||p[5]>1||p[6]||p[7])return 0;
 for(unsigned i=8;i<48;i+=8)if(get(p+i)>MAX)return 0;
 for(unsigned i=48;i<R;i++)if(p[i])return 0;
 if(p[5])return p[4]==1&&get(p+24)>0&&get(p+40)>0&&get(p+32)<=get(p+40);
 return !get(p+24)&&!get(p+32)&&!get(p+40);
}
void rts_init(rts *s){if(!s)return;for(unsigned i=0;i<4096;i++)s->slab[i]=0;s->head=0;s->count=0;s->dropped=0;}
/* 0 accepted, 1 full, -1 invalid. No concurrent use or aliased input/output. */
int rts_push(rts *s,const uint8_t *p,size_t n){
 if(!s||!rts_valid(p,n))return -1;
 if(s->count==N){if(s->dropped<MAX)s->dropped++;return 1;}
 unsigned at=(s->head+s->count)%N;for(unsigned i=0;i<R;i++)s->slab[64+at*R+i]=p[i];s->count++;return 0;
}
int rts_pop(rts *s,uint8_t *p,size_t n){
 if(!s||!p||n!=R)return -1;
 if(!s->count)return 1;
 for(unsigned i=0;i<R;i++){p[i]=s->slab[64+s->head*R+i];s->slab[64+s->head*R+i]=0;}
 s->head=(s->head+1)%N;s->count--;return 0;
}
