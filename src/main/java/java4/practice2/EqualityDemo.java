package java4.practice2;

import java.util.Objects;

public final class EqualityDemo {
    private EqualityDemo() {
    }

    public static void run() {
        Point point = new Point(1, 2);
        ColoredPoint coloredPoint = new ColoredPoint(1, 2, "red");

        System.out.println("point.equals(coloredPoint): " + point.equals(coloredPoint));
        System.out.println("coloredPoint.equals(point): " + coloredPoint.equals(point));
        System.out.println("Симметрия нарушена: " + (point.equals(coloredPoint) != coloredPoint.equals(point)));

        StrictPoint strictPoint = new StrictPoint(1, 2);
        StrictColoredPoint strictColored = new StrictColoredPoint(1, 2, "red");
        System.out.println("Строгое равенство: " + strictPoint.equals(strictColored));

        ColoredPointComposition composition = new ColoredPointComposition(point, "red");
        System.out.println("Композиция: " + composition.equals(new ColoredPointComposition(new Point(1, 2), "red")));
    }

    static class Point {
        protected final int x;
        protected final int y;

        Point(int x, int y) {
            this.x = x;
            this.y = y;
        }

        @Override
        public boolean equals(Object other) {
            if (this == other) {
                return true;
            }
            if (!(other instanceof Point point)) {
                return false;
            }
            return x == point.x && y == point.y;
        }

        @Override
        public int hashCode() {
            return Objects.hash(x, y);
        }
    }

    static final class ColoredPoint extends Point {
        private final String color;

        ColoredPoint(int x, int y, String color) {
            super(x, y);
            this.color = color;
        }

        @Override
        public boolean equals(Object other) {
            if (this == other) {
                return true;
            }
            if (!(other instanceof ColoredPoint coloredPoint)) {
                return false;
            }
            return super.equals(coloredPoint) && color.equals(coloredPoint.color);
        }

        @Override
        public int hashCode() {
            return Objects.hash(super.hashCode(), color);
        }
    }

    static final class StrictPoint {
        private final int x;
        private final int y;

        StrictPoint(int x, int y) {
            this.x = x;
            this.y = y;
        }

        @Override
        public boolean equals(Object other) {
            if (this == other) {
                return true;
            }
            if (other == null || getClass() != other.getClass()) {
                return false;
            }
            StrictPoint point = (StrictPoint) other;
            return x == point.x && y == point.y;
        }

        @Override
        public int hashCode() {
            return Objects.hash(x, y);
        }
    }

    static final class StrictColoredPoint {
        private final int x;
        private final int y;
        private final String color;

        StrictColoredPoint(int x, int y, String color) {
            this.x = x;
            this.y = y;
            this.color = color;
        }

        @Override
        public boolean equals(Object other) {
            if (this == other) {
                return true;
            }
            if (other == null || getClass() != other.getClass()) {
                return false;
            }
            StrictColoredPoint point = (StrictColoredPoint) other;
            return x == point.x && y == point.y && color.equals(point.color);
        }

        @Override
        public int hashCode() {
            return Objects.hash(x, y, color);
        }
    }

    static final class ColoredPointComposition {
        private final Point point;
        private final String color;

        ColoredPointComposition(Point point, String color) {
            this.point = Objects.requireNonNull(point, "point");
            this.color = Objects.requireNonNull(color, "color");
        }

        @Override
        public boolean equals(Object other) {
            if (this == other) {
                return true;
            }
            if (!(other instanceof ColoredPointComposition that)) {
                return false;
            }
            return point.equals(that.point) && color.equals(that.color);
        }

        @Override
        public int hashCode() {
            return Objects.hash(point, color);
        }
    }
}
