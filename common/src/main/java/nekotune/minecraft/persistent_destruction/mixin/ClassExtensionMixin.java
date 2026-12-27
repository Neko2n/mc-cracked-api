package nekotune.minecraft.persistent_destruction.mixin;

@FunctionalInterface
public interface ClassExtensionMixin<T> {
    public T persistent_destruction$getExtension();
}
