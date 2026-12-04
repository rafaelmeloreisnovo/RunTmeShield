/* Host sanitizer harness only. */
#include <assert.h>
#include <stdio.h>
#include "shield.c"
int main(void){
 rts s;uint8_t b[64]={82,84,83,49};rts_init(&s);
 assert(rts_push(&s,0,64)==-1&&rts_push(&s,b,63)==-1&&rts_pop(&s,b,65)==-1&&rts_pop(&s,b,64)==1);
 assert(rts_valid(b,64));for(unsigned i=48;i<64;i++){b[i]=1;assert(!rts_valid(b,64));b[i]=0;}
 for(unsigned i=15;i<48;i+=8){b[i]=128;assert(!rts_valid(b,64));b[i]=0;}
 b[4]=5;assert(!rts_valid(b,64));b[4]=0;b[5]=1;assert(!rts_valid(b,64));b[5]=0;b[6]=1;assert(!rts_valid(b,64));b[6]=0;
 for(unsigned i=0;i<63;i++)assert(rts_push(&s,b,64)==0);
 assert(rts_push(&s,b,64)==1&&s.dropped==1);s.dropped=INT64_MAX;assert(rts_push(&s,b,64)==1&&s.dropped==INT64_MAX);
 for(unsigned i=0;i<63;i++)assert(rts_pop(&s,b,64)==0);
 assert(rts_pop(&s,b,64)==1&&s.count==0);
 for(unsigned i=0;i<4096;i++)assert(!s.slab[i]);
 puts("PASS_SCOPED C boundary + ASan/UBSan");return 0;
}
