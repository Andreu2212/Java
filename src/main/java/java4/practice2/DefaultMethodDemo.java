package java4.practice2;

public final class DefaultMethodDemo {
    private DefaultMethodDemo() {
    }

    public static void run() {
        ConflictingCourse course = new ConflictingCourse();
        System.out.println("Явное разрешение конфликта: " + course.describe());
        System.out.println("Вызов через Auditable: " + ((Auditable) course).describe());
        System.out.println("Вызов через Notifiable: " + ((Notifiable) course).describe());
    }

    interface Auditable {
        default String describe() {
            return "auditable";
        }
    }

    interface Notifiable {
        default String describe() {
            return "notifiable";
        }
    }

    static final class ConflictingCourse implements Auditable, Notifiable {
        @Override
        public String describe() {
            return Auditable.super.describe() + "+" + Notifiable.super.describe();
        }
    }
}
