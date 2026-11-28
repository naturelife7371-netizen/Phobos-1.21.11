# Port verification scripts

## `verify_port.ps1`

Read-only verification helper for the Fabric 1.21.11 port of `3arthh4ck-1.8.5`.
It reports the state of the port; it does **not** fix, rewrite, generate, build,
or delete anything, and it never runs Gradle. Only file reads and hash
computation are performed.

Requires Windows PowerShell 5.1 or newer (no PowerShell 7-only syntax).

### Usage

From the project root (the folder containing `3arthh4ck-1.8.5.zip` and `src`):

```powershell
powershell.exe -NoProfile -ExecutionPolicy Bypass -File .\scripts\verify_port.ps1
```

If your execution policy already allows local scripts, this also works:

```powershell
.\scripts\verify_port.ps1
```

The project root is derived from the script's own location, so the command can
be run from any working directory. An alternative root can be supplied with
`-Root` (for example `.\scripts\verify_port.ps1 -Root C:\some\other\checkout`).

### What it checks

1. **Archive hash** — computes the SHA-256 of `3arthh4ck-1.8.5.zip` and verifies
   it still starts with `4052BB0CD7F177D8`. The full hash is printed.
2. **Java file counts** — counts `.java` entries inside the ZIP and `.java`
   files under `src\main\java`, and prints both numbers plus the delta. A
   non-zero delta is informational: the target tree drops Forge-only sources
   and adds Fabric-specific ones, so the counts are not expected to be equal.
3. **Legacy token scan** — scans **only** target files under
   `src\main\java` (never the ZIP or the extracted `3arthh4ck-1.8.5` folder)
   for these Forge / 1.12.2 tokens: `net.minecraftforge`,
   `net.minecraft.client.Minecraft;`, `net.minecraft.client.gui.inventory`,
   `InventoryPlayer`, `EntityLivingBase`, `EntityPlayerSP`, `AxisAlignedBB`,
   `EnumFacing`, `IBlockState`, `ResourceLocation`, `GlStateManager`,
   `Tessellator.getInstance`, `posX`, `posY`, `posZ`, `motionX`, `motionY`,
   `motionZ`, `rotationYaw`, `rotationPitch`, `isDead`, `@SubscribeEvent`.
   Matching is an exact, case-sensitive literal substring check (not regex).
4. **Per-token report** — for every token prints the number of affected files
   and total occurrences (repeats in one file count separately), then lists
   the first 20 offending files with paths relative to `src\main\java`. If more
   than 20 files match, the remaining count is shown.
5. **Real modules** — confirms `src\main\java\me\earth\earthhack\impl\modules\`
   exists, counts the `.java` files under it recursively, checks that no stale
   `Ported shell` markers remain, and verifies that `fabric\Bootstrap.java`
   registers at least 165 modules.
6. **Summary** — prints per-check `[PASS]`, `[WARN]`, or `[FAIL]` lines followed
   by a `RESULT` line.

Every target file is read once and checked against all tokens, so the scan stays
fast even for a couple of thousand sources. Unreadable files are skipped and
reported as a warning rather than aborting the run.

### Result and exit codes

| Result  | Meaning                                                        | Exit code |
| ------- | -------------------------------------------------------------- | --------- |
| `PASS`  | All checks clean: no legacy tokens and no failures.             | `0`       |
| `WARN`  | No hard failure, but legacy tokens or unreadable files remain.  | `1`       |
| `FAIL`  | Hash mismatch, missing/unreadable ZIP, missing sources, no real modules, or too few Bootstrap registrations. | `1` |

In PowerShell, read the result with `$LASTEXITCODE` after running the script.
A `WARN` is intentionally treated as a non-zero exit so it can be caught in CI.

### Notes

- The archive hash prefix is the SHA-256 prefix; other hash algorithms will not
  match it.
- `posX`-style tokens are checked case-sensitively, so modern names such as
  `getX()` or `lastX` do not trigger them.
- The script is a diagnostic only: interpret the per-token list manually and
  make any porting changes separately.
