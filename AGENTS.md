# RunTmeShield — AGENTS.md

Status: ROADMAP_ONLY; claim_allowed=false. Repository ID 1483097680. This repository owns the authorial diagnostic core, not Frida itself. Public repository: no private screenshots, payload, credentials, internal receipts or proprietary dependency bytes may enter it.

## Entry and reconstruction
1. Read this file, then ROADMAP.md and contracts/roadmap.v1.json if present. Missing = TOKEN_VAZIO, not PASS. Resolve exact HEAD, local scope, authority, current evidence, prerequisites and rollback before changes.
2. Use the producer contracts at https://github.com/rafaelmeloreisnovo/frida-desktop/blob/main/docs/START_HERE.md and https://github.com/rafaelmeloreisnovo/RafGitTools/blob/main/AGENTS.md; federation routing belongs to Mapa. Bind exact commit/blob at execution, not moving main URLs.
3. Select earliest unclosed gate whose dependencies are satisfied. Work on a bounded branch. No merge, release, automatic activation, ACL changes or device attachment without separate authority.
4. Each packet: ID, parent/supersedes, source ref, scope, owner role, objective, inputs, outputs, budget, threat, license, falsifier, acceptance, stop, rollback, evidence ref. Preserve absent/unknown/not_run/fail/empty distinctions.
5. SOURCE != ARTIFACT != EXECUTION != EVIDENCE != CLAIM. Assignment != execution. CI != device. Write append-only receipt and readback; never hardcode PASS.

## Architecture invariants
- Android platform shell: Java first, primitive arrays and bounded state; framework calls only at explicit platform boundaries. Pure authorial logic for simple arithmetic, Gregorian calendar conversion, endian encoding and bounded parsing where justified. Do not replace platform time sources, timezone rules, cryptography, TLS, signing, entropy or permission enforcement with homemade substitutes.
- Portable core: C freestanding, caller-owned fixed arena, no malloc, no libc in core; platform adapters separate. Audit compiler-generated helpers and undefined symbols. Bounds, checked arithmetic, lifetime, alignment, endianness, failure status and concurrency ownership are explicit.
- ASM only after baseline: inline asm for measured leaf operations, constraints/clobbers and ABI verified; standalone ARMv7/AArch64 microkernels for justified specialization; .inst/.word opcodes only with mnemonic source, decoder/disassembly parity, architecture/mode/endian checks and identical tests. No obfuscation or dynamic executable buffers. Preserve debug mappings privately as appropriate; stripping is not security.
- Gradle/JNI/NDK/SDK are explicit build/OS adapters, not business logic. Batch JNI, no blocking UI, no hidden APIs or permission bypass. 4 KiB slabs are logical units, not assumed OS page size. Check 4/16 KiB compatibility, ARMv7/AArch64 separately.
- Frida adapter opt-in, own apps or explicitly authorized lab only; no payload capture, credential interception, anti-analysis, unauthorized attach, network forwarding or automatic telemetry. Offline synthetic fixture first.
- Supply chain: pinned source/toolchain, dependency allowlist, license and provenance by component, reproducible build attempt, SBOM, signatures/verification, consumer hash and ABI checks. No secrets or proprietary bytes in public repo; no remote executable download at runtime.
- Proprietary data stays in authorized private custody; Supabase service roles/ACL and writer lease must be verified before any write. RafGitTools may provide compiled artifacts only via verified producer/consumer contract; no assumption of existing endpoint. Never embed service-role keys in APK.
- No new third-party code or license grant until author chooses license and component rights are verified. No reuse of Frida code under invented terms.

## Stop conditions
Fail closed on unknown target, license, ACL, ABI, unexpected dependency, overflow, budget, provenance, or invalid receipt. Continue independent read-only work. Rollback by disabling adapter or reverting via successor commit, never erasing evidence. Runtime not yet implemented.
