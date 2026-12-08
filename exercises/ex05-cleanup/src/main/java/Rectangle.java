/**
 * An axis-aligned rectangle with a width and a height that can be scaled and
 * compared by area.
 */
public class Rectangle {
  private double width;
  private double height;

  /**
   * Creates a rectangle with the given dimensions.
   *
   * @param width the rectangle's width
   * @param height the rectangle's height
   */
  public Rectangle(double width, double height) {
    this.width = width;
    this.height = height;
  }

  /**
   * Returns the area of this rectangle.
   *
   * @return the width multiplied by the height
   */
  public double area() {
    return width * height;
  }

  /**
   * Scales this rectangle in place, multiplying both its width and its height by
   * {@code factor}.
   *
   * @param factor the amount to multiply each dimension by
   */
  public void scale(double factor) {
    width = width * factor;
    height = height * factor;
  }

  /**
   * Reports whether this rectangle has a strictly larger area than
   * {@code other}.
   *
   * @param other the rectangle to compare with
   * @return true if this rectangle's area is greater than other's, false
   *     otherwise (including when the areas are equal)
   */
  public boolean isLargerThan(Rectangle other) {
    return area() > other.area();
  }
}
