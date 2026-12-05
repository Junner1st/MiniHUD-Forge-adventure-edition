package fi.dy.masa.minihud.compat.iceandfire;

import java.lang.reflect.Method;
import java.util.Optional;
import java.util.OptionalInt;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.util.Identifier;
import net.neoforged.neoforge.entity.PartEntity;

public final class IceAndFireCompat
{
    private static final ClassValue<Optional<Method>> DRAGON_STAGE_METHOD = new ClassValue<>()
    {
        @Override
        protected Optional<Method> computeValue(Class<?> type)
        {
            try
            {
                return Optional.of(type.getMethod("getDragonStage"));
            }
            catch (NoSuchMethodException | SecurityException e)
            {
                return Optional.empty();
            }
        }
    };

    private IceAndFireCompat() { }

    public static OptionalInt getDragonStage(Entity target)
    {
        Entity entity = target instanceof PartEntity<?> part ? part.getParent() : target;
        Identifier id = EntityType.getId(entity.getType());

        if (!id.getNamespace().equals("iceandfire") ||
            !switch (id.getPath())
            {
                case "fire_dragon", "ice_dragon", "lightning_dragon" -> true;
                default -> false;
            })
        {
            return OptionalInt.empty();
        }

        Optional<Method> method = DRAGON_STAGE_METHOD.get(entity.getClass());

        if (method.isPresent())
        {
            try
            {
                Object value = method.get().invoke(entity);
                if (value instanceof Integer stage)
                {
                    return OptionalInt.of(stage);
                }
            }
            catch (ReflectiveOperationException | SecurityException e)
            {
                // Ice and Fire CE is optional, so an incompatible version adds no info line.
            }
        }

        return OptionalInt.empty();
    }
}
