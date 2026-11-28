# `MixinGuiNewChat` 1.21.11 port notes

Validated with `javap` against
`minecraft-merged-1.21.11-net.fabricmc.yarn.1_21_11.1.21.11+build.6-v2.jar`.

## Annotation validation

| Annotation | Target | Result |
| --- | --- | --- |
| `@Shadow` fields | `messages`, `visibleMessages`, `messageHistory`, `scrolledLines`, `hasUnreadNewMessages`, `client` | all exist with expected types |
| `@Shadow` methods | `clear(boolean)`, `getVisibleLineCount()`, `getChatScale()`, `addMessage(Text)`, `addMessage(ChatHudLine)`, `addVisibleMessage(ChatHudLine)` | all exist |
| `@Accessor` | `scrolledLines`, `hasUnreadNewMessages` | both exist |
| `@Inject` | `isChatFocused()`, `clear(boolean)`, `getVisibleLineCount()`, `logChatMessage(ChatHudLine)`, 3-arg `addMessage`, `addVisibleMessage(ChatHudLine)`, private `render(ChatHud$Backend,IIZ)` | all exist; HEAD/RETURN and handler descriptors verified |
| `@Redirect` | `Backend.fill` in `method_75802`, `Text.getString()` in `logChatMessage`, `List.addFirst` in `addVisibleMessage`, plus the restored text path | all exist; handler descriptors verified |

No annotation targets a removed 1.8.5 method (`drawChat`,
`drawStringWithShadow`, `setChatLine`, `getChatComponent`, `removeMessage`).

## Restored legacy rendering

- `drawStringWithShadowHook` is no longer dropped. In 1.21.11 text is rendered
  by `ChatHud$1` through `ChatHud$Backend.text(OrderedText)`, so
  `renderTextHook` temporarily rewrites each `ChatHudLine.Visible` content
  before the render pass and `restoreVisibleTextHook` puts the original records
  back afterward. Media conversion and time-stamp prefixing are restored.
- `TimeAnimation` entries are registered when visible lines are added and the
  animation clock is advanced once per completed entry during rendering.
- The legacy horizontal animation offset cannot be represented by
  `OrderedText`, and a real `ChatHud$1` hook would require adding a separate
  mixin to `earthhack.mixins.json` (outside the changed-file scope). That single
  visual offset is the only intentionally omitted legacy effect.
- `drawRectHook` remains retargeted to the private static `method_75802`, where
  the per-line background `Backend.fill` actually lives.

## Events

`ChatEvent.Clear`, `Log`, and `Send` keep the validated 1.21.11 behavior:
`Clear` on `clear(boolean)`, `Log` on cancellable `logChatMessage` (console
logging only), and `Send` on the 3-arg `addMessage`. `invokeSetChatLine` still
avoids recursive replay by calling the private vanilla helpers.

## Verification

`javac -proc:none` produced no diagnostics for `MixinGuiNewChat.java`; Gradle
was not run.
