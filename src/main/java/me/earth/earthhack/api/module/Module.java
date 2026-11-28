package me.earth.earthhack.api.module;

import me.earth.earthhack.api.event.bus.api.Listener;
import me.earth.earthhack.api.event.bus.api.Subscriber;
import me.earth.earthhack.api.event.bus.instance.Bus;
import me.earth.earthhack.api.module.data.DefaultData;
import me.earth.earthhack.api.module.data.ModuleData;
import me.earth.earthhack.api.module.util.Category;
import me.earth.earthhack.api.module.util.Hidden;
import me.earth.earthhack.api.setting.Complexity;
import me.earth.earthhack.api.setting.Setting;
import me.earth.earthhack.api.setting.SettingContainer;
import me.earth.earthhack.api.setting.event.SettingEvent;
import me.earth.earthhack.api.setting.settings.BindSetting;
import me.earth.earthhack.api.setting.settings.BooleanSetting;
import me.earth.earthhack.api.setting.settings.EnumSetting;
import me.earth.earthhack.api.setting.settings.StringSetting;
import me.earth.earthhack.api.util.bind.Bind;
import me.earth.earthhack.api.util.bind.Toggle;
import me.earth.earthhack.api.util.interfaces.Displayable;
import me.earth.earthhack.api.util.interfaces.Globals;
import me.earth.earthhack.api.util.interfaces.Hideable;
import me.earth.earthhack.api.util.interfaces.Nameable;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * A Module.
 */
public abstract class Module extends SettingContainer
        implements Globals, Subscriber, Hideable, Displayable, Nameable
{
    /** Listeners for the EventBus. */
    protected final List<Listener<?>> listeners = new ArrayList<>();
    private final AtomicBoolean enableCheck = new AtomicBoolean();
    private final AtomicBoolean inOnEnable  = new AtomicBoolean();
    /** Enabled state written to configs. Automatic logout/shutdown
     *  disables must not overwrite the state the user actually saved. */
    private volatile boolean configEnabled;
    private final AtomicBoolean suppressConfigState = new AtomicBoolean();

    private final Setting<String> name;
    private final Setting<Bind> bind =
        register(new BindSetting("Bind", Bind.none()));
    private final Setting<Hidden> hidden =
        register(new EnumSetting<>("Hidden", Hidden.Visible))
            .setComplexity(Complexity.Medium);
    private final Setting<Boolean> enabled =
        register(new BooleanSetting("Enabled", false));
    private final Setting<Toggle> bindMode =
        register(new EnumSetting<>("Toggle", Toggle.Normal))
            .setComplexity(Complexity.Medium);

    private final Category category;
    private ModuleData<?> data;

    /** Kept for the restored GUI, which supplies a description directly. */
    private final String legacyDescription;

    /**
     * Creates a new Module. It's important that the given name
     * does not contain any whitespaces and that no modules with the
     * same name exist. A modules name is its unique identifier.
     *
     * @param name the name for the new module.
     * @param category the category of the new module.
     */
    public Module(String name, Category category)
    {
        this(name, category, null);
    }

    private Module(String name, Category category, String description)
    {
        this.name = register(new StringSetting("Name", name))
            .setComplexity(Complexity.Medium);
        this.category = category;
        this.legacyDescription = description;
        this.data     = new DefaultData<>(this);
        this.enabled.addObserver(this::onEnabledEvent);
    }

    /**
     * Bridge for the module shells ported alongside the restored GUI.
     */
    protected Module(String name, String description,
                     me.earth.earthhack.api.module.Category category)
    {
        this(name, fromFabricCategory(category), description);
    }

    private static Category fromFabricCategory(
            me.earth.earthhack.api.module.Category category)
    {
        if (category == null) {
            return Category.Misc;
        }
        switch (category) {
            case COMBAT: return Category.Combat;
            case MISC: return Category.Misc;
            case RENDER: return Category.Render;
            case MOVEMENT: return Category.Movement;
            case PLAYER: return Category.Player;
            case CLIENT: return Category.Client;
            default: return Category.Misc;
        }
    }

    protected void onEnabledEvent(SettingEvent<Boolean> event) {
        if (event.isCancelled())
        {
            return;
        }

        enableCheck.set(event.getValue());
        if (!suppressConfigState.get())
        {
            configEnabled = event.getValue();
        }
        if (event.getValue() && !Bus.EVENT_BUS.isSubscribed(this))
        {
            inOnEnable.set(true);
            onEnable();
            inOnEnable.set(false);
            if (enableCheck.get())
            {
                Bus.EVENT_BUS.subscribe(this);
            }
        }
        else if (!event.getValue()
            && (Bus.EVENT_BUS.isSubscribed(this) || inOnEnable.get()))
        {
            Bus.EVENT_BUS.unsubscribe(this);
            onDisable();
        }
    }

    @Override
    public String getName()
    {
        return name.getInitial();
    }

    @Override
    public String getDisplayName()
    {
        return name.getValue();
    }

    @Override
    public void setDisplayName(String name)
    {
        this.name.setValue(name);
    }

    public final void toggle()
    {
        if (isEnabled())
        {
            disable();
        }
        else
        {
            enable();
        }
    }

    public final void enable()
    {
        if (!isEnabled())
        {
            enabled.setValue(true);
        }
    }

    public final void disable()
    {
        if (isEnabled())
        {
            enabled.setValue(false);
        }
    }

    /**
     * Marks an automatic logout/death/shutdown disable. The module still
     * turns off at runtime, but the saved Enabled value stays untouched so
     * the module is restored on the next launch, as on 1.12.2.
     */
    public final void suppressConfigState(boolean suppress)
    {
        suppressConfigState.set(suppress);
    }

    public final boolean isEnabledForConfig()
    {
        return configEnabled;
    }

    public final void load()
    {
        if (this.isEnabled() && !Bus.EVENT_BUS.isSubscribed(this))
        {
            Bus.EVENT_BUS.subscribe(this);
        }

        onLoad();
    }

    public boolean isEnabled()
    {
        return enableCheck.get();
    }

    public String getDisplayInfo()
    {
        return null;
    }

    public Category getCategory()
    {
        return category;
    }

    public ModuleData<?> getData()
    {
        return data;
    }

    public void setData(ModuleData<?> data)
    {
        if (data != null)
        {
            this.data = data;
        }
    }

    public Bind getBind()
    {
        return bind.getValue();
    }

    public void setBind(Bind bind)
    {
        this.bind.setValue(bind);
    }

    public Toggle getBindMode()
    {
        return bindMode.getValue();
    }

    @Override
    public void setHidden(Hidden hidden)
    {
        this.hidden.setValue(hidden);
    }

    @Override
    public Hidden isHidden()
    {
        return hidden.getValue();
    }

    protected void onEnable()
    {
        /* Implemented by the module */
    }

    protected void onDisable()
    {
        /* Implemented by the module */
    }

    protected void onLoad()
    {
        /* Implemented by the module */
    }

    @Override
    public Collection<Listener<?>> getListeners()
    {
        return listeners;
    }

    @Override
    public int hashCode()
    {
        return this.name.getInitial().hashCode();
    }

    // TODO: this is shit!!!!
    @Override
    public boolean equals(Object o)
    {
        if (o == this)
        {
            return true;
        }
        else if (o instanceof Module)
        {
            String name = this.name.getInitial();
            return name != null && name.equals(((Module) o).name.getInitial()) && this.getClass() == o.getClass();
        }

        return false;
    }

    // --- Compatibility surface used by the restored 1.21.11 GUI shells ---

    public String name()
    {
        return getName();
    }

    public String description()
    {
        return legacyDescription != null ? legacyDescription : data.getDescription();
    }

    public me.earth.earthhack.api.module.Category category()
    {
        if (category == null || category.getName() == null) {
            return me.earth.earthhack.api.module.Category.MISC;
        }

        try {
            return me.earth.earthhack.api.module.Category.valueOf(
                    category.getName().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException e) {
            // Config-Gui and plugins can use custom Categories.
            return me.earth.earthhack.api.module.Category.MISC;
        }
    }

    public int key()
    {
        return getBind().getKey();
    }

    public void key(int code)
    {
        this.bind.setValue(Bind.fromKey(code));
    }

    public Collection<Setting<?>> settings()
    {
        return getSettings();
    }

}
