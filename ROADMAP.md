# RunTmeShield — Roadmap V1

State: PROPOSED / documentation only. claim_allowed=false. Read AGENTS.md first. Reconstruct from exact Git refs, not chat context.

## Intended architecture

L0 authorial pure algorithms (Java primitives and freestanding C reference); L1 fixed arena and bounded event codec; L2 optional measured ARM kernels; L3 Android Java shell + narrow JNI/NDK/SDK/Gradle; L4 opt-in Frida adapter; L5 offline Doctor and Shield; L6 evidence and federated artifact delivery. Dependencies point inward; platform and network never enter L0/L1. The public repository contains only synthetic fixtures and non-sensitive contracts.

### Language decision table
| Choice | Admission | Reject when |
|---|---|---|
| Java primitive loops/arrays | portable deterministic logic, no allocation per event after initialization | worsens measured correctness, memory, latency or readability |
| Freestanding C | fixed-width integer codec, bounded processing, explicit caller memory | requires unapproved runtime, UB, unbounded allocations |
| Inline ASM | measured hot leaf, compiler constraints and clobbers known | portable C wins or ABI/optimizer parity fails |
| Standalone .S | independently testable architecture-specific kernel | extra transition/dispatch cost negates gain |
| .inst/.word literal opcode | exact mnemonic + instruction word + decoder output + test parity | unknown mode/ISA/endianness, relocations, loss of auditability |
| NEON | runtime feature dispatch with scalar fallback | unsupported CPU, unaligned or out-of-range access, incorrect tail |
| Platform SDK | time acquisition, filesystem, permissions, UI, crypto and other trusted boundary services | unnecessary business-logic dependencies |

Do not equate hex with reduced code size or safety. Compare .text/.rodata, relocations, exported/undefined symbols, instruction count, branch behavior and full artifact size. Preserve symbolization mapping, use standard compiler hardening where compatible, and test instead of disabling mitigations.

## Roadmap gates
| ID | Dependencies | Deliverable / acceptance | Falsifier |
|---|---|---|---|
| G00 | none | establish repo authority, exact HEAD, license decision, public/private boundaries, owner and rollback | unknown rights or private data in public tree |
| G01 | G00 | versioned event, status, privacy and ABI contracts; synthetic OOM/LMKD/ANR/unknown vectors; separate signature/occurrence/transmission | malformed input, ambiguity, unexpected field accepted |
| G02 | G01 | Java primitive reference: hand-coded Gregorian UTC day conversion, integer/endian codec, bounded scanner; platform clock injection; no per-event object allocation | leap-year/century, negative epoch, overflow, malformed UTF-8/length, wrong endian |
| G03 | G01,G02 | C11 freestanding equivalent, fixed caller-owned arena and ring; budget cap and explicit drop count; no hidden allocation | overrun, wraparound, full queue, race, unresolved helper, parity failure |
| G04 | G03 | baseline benchmark scalar Java/C; optional ARMv7/AArch64/NEON/inline ASM and opcode experiments | mismatch, no measurable gain, ABI failure, bad feature fallback |
| G05 | G02,G03 | Android shell Java-first, JNI batches, UI responsive, pinned build, inspect DEX/ELF/APK, ARMv7/AArch64 and 4/16 KiB pages | API incompatibility, JNI exception/ref leak, alignment or UI failure |
| G06 | G01,G05 | Frida external opt-in bridge only to owned/authorized lab, interface version negotiation, no payload; no duplicated Frida core | unauthorized target, excess events, invalid ABI, adapter disabled still active |
| G07 | G03,G06 | Doctor/Shield offline classifier, dedup signature vs occurrence, bounded queue, uncertainty tags, ZIP manifest | leak of sensitive fields, unbounded growth, lost event count, corrupt ZIP accepted |
| G08 | G00,G05 | RafGitTools build producer/consumer contract, pinned artifacts, SBOM/license, attestations, verified hashes/signatures, compatibility, rollback | wrong digest, unsigned/untrusted build, incompatible ABI, dependency drift |
| G09 | G07,G08 | authorized private Supabase receipt/metadata route, schema/ACL/lease/readback; public opaque pointer only | unauthorized access, replay, duplicate or private export |
| G10 | G05,G06,G07,G08 | real authorized device trials, baseline vs instrumented, RSS/PSS/heap/GC/CPU/latency/size/drop counts, recovery and regression | overhead beyond budget, crash, causal claim without independent test |

All G00–G10 remain NOT_RUN; documentation creation does not close G00 licensing.

## Arena and minimal information
Candidate logical slab 4096 bytes and record 64 bytes; arithmetic alone gives 64 slots if no header, 63 with a 64-byte header. Not an ABI promise; compare exact Frida RFL source. Arena initialized once; checked offset/length, explicit alignment, bounded capacity, SPSC first (or single owner), explicit overflow status and counters, no pointers in serialized records. Java arrays remain managed by ART; no claim of static native placement or zero GC. Do not share mutable Java/C storage without tested lifetime and ordering. Limit archive size and input count; never hold entire log/ZIP in memory. No raw conversation content or network payload. Keep signature and occurrence distinct, transmission only with its own evidence.

## Authorial logic and platform boundary
Implement deterministic calendar arithmetic (proleptic Gregorian, UTC epoch day) with leap-century, signed range and floor-division vectors. Clock retrieval, locale/timezone/DST, OS permission, storage and cryptographic trust remain platform adapters; do not reimplement cryptography/TLS or disable platform checks. Compare simple handwritten logic against trusted test oracle, not production dependency. Track TAIL (remainder, fallback, boundary behavior) and SHADOW (implicit runtime dependencies, allocations, generated helpers, unobserved side effects). For each module document imports, syscalls, undefined symbols, generated code, licensing, and measurements.

## Supply chain and custody
RafGitTools is executor, Mapa router, RunTmeShield producer, Frida event producer. Supabase stores proprietary metadata/evidence only in approved private schema and scoped roles. Compiled private dependencies belong in approved artifact custody, never public Git history or client APK secrets. No remote runtime code loading. Candidate contract includes producer/ref, toolchain digest, ABI/API/page alignment, source/license refs, SBOM, artifact sha256, signature/attestation verification, consumer ref, negative tests, rollback and receipt. Verify producer AND consumer; do not presume this service exists. No DB schema/ACL/automation modifications authorized here.

## Reconstruction and work selection
Read AGENTS.md -> this roadmap -> contracts/roadmap.v1.json -> exact producer sources -> earliest unclosed prerequisite -> test baseline -> bounded change -> negative tests -> receipt/readback. Every gate closure requires named tests, exact ref, environment, artifacts, observed outputs, failure/rollback, scope, and predecessor. CI and physical tests separate; missing evidence TOKEN_VAZIO. Do not automatically promote ACTIVE. Rollback by disabling adapter or successor revert preserving receipts. No merge/release on this roadmap.

## References
- Frida producer: https://github.com/rafaelmeloreisnovo/frida-desktop/blob/main/docs/START_HERE.md
- Frida licensing root: https://github.com/rafaelmeloreisnovo/frida-desktop/blob/main/COPYING (component rights still require audit)
- RafGitTools: https://github.com/rafaelmeloreisnovo/RafGitTools/blob/main/AGENTS.md
- Android JNI: https://developer.android.com/ndk/guides/jni-tips
- Android page size: https://developer.android.com/guide/practices/page-sizes
