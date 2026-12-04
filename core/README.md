# Offline core V1 — implementation and reconstruction

This successor implements an original, synthetic, local-only slice of G01–G03. No AI training, model, dataset ingestion, autonomous decisions or Frida attachment. G00 rights for imports/distribution remain pending; author authorized writing this original program in this repository. No third-party source imported or license grant asserted. No private content.

## Contract RTS1 (candidate; not Frida RFL)
64 bytes, little-endian, no text or payload fields.
- 0..3: ASCII RTS1; 4: kind 0 unknown, 1 Java OOM, 2 LMKD, 3 ANR, 4 other; 5: presence (0 absent, 1 metrics supplied only for Java OOM); 6..7 zero.
- 8..15 sequence, 16..23 caller monotonic timestamp (unit nanoseconds by producer contract; no clock acquisition); 24..31 requested bytes, 32..39 free bytes, 40..47 limit bytes. All nonnegative 63-bit integers. Presence 0 requires three metrics zero but means absent, not observed zero; presence 1 permits free=0 and requires requested and limit positive, free<=limit. 48..63 reserved zero.
- Kind is caller assertion; parser does not establish cause, signature identity or transmission. No signature dedup or transmission record yet. Unknown is not OOM. Reject unknown version/kind/flags, reserved nonzero, high sign bit and invalid length. Fixed format minimizes fields but does not prove sender cannot encode sensitive values in numeric fields; trusted adapter and privacy test required.
- Push returns 0 accepted, 1 full (drop newest; saturating drop counter), -1 invalid; pop returns 0 copied, 1 empty, -1 invalid. Invalid events not counted as capacity drops. No concurrent use; initialized state owned by one caller, input/output must be valid and nonaliasing with C state. No raw pointers stored in wire format.
- 4096-byte logical slab, 64 bytes reserved, 63 slots; control lives outside slab. Host C struct measured 4112 bytes, not 4096 total. Java heap layout not measured. Native caller can supply static storage; no allocation by core; Java allocates byte array once per instance. No claim zero GC or zero native heap.
- Java Gregorian calendar day for 1..9999, invalid sentinel Long.MIN_VALUE outside valid range. No platform clock, timezone or DST.

## Reproduce on host from this branch
From repository root:
```sh
python3 core/test.py
D=$(mktemp -d)
javac -d "$D" core/Shield.java core/Boundary.java
java -cp "$D" Boundary
clang -std=c11 -Wall -Wextra -Werror -O1 -g -fsanitize=address,undefined core/boundary.c -o "$D/boundary"
"$D/boundary"
for t in aarch64-linux-android armv7a-linux-androideabi; do
  clang --target="$t" -std=c11 -O2 -Wall -Wextra -Werror -ffreestanding -fno-builtin -c core/shield.c -o "$D/$t.o"
  nm -u "$D/$t.o"
  readelf -h "$D/$t.o"
  size "$D/$t.o"
done
```
Python harness uses test-only hosted libraries, deterministic seed and ctypes; JDK oracle is test-only. Tests are not production dependencies. Do not run Python with -O (assertions required). The ctypes harness uses default argument conversion for small size arguments; full ABI FFI boundary not yet validated. Toolchain pinning and Android linker are separate gates.

## DMAIC and closure
Define: no unbounded queue or ambiguous event state. Measure: base documentation-only, no measured runtime baseline; now count acceptance, rejections, drops, text size and undefined references. Analyze: OOM allocation, full queue, invalid input, sign overflow and unknown classifications; no causal claim. Improve: bounded FIFO and pure primitive Java/C. Control: oracle, cross-language fixtures, sanitizers, exact blob identity, explicit scoped gaps; no statistical Six Sigma or DPMO claim.
Next: type signature/occurrence/transmission as distinct contracts, validate C public API/header and FFI types, additional semantic and fuzz negatives, baseline performance on authorized device, only then choose ASM/NEON. Android shell, Frida, ZIP, dependency distribution and Supabase remain NOT_RUN. No runtime or data federation promotion. Rollback by leaving branch unused or successor revert; preserve test evidence.
