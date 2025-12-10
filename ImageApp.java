/*
  ImageApp: 
 */
import java.awt.Color;

public class ImageApp
{
  public static void main(String[] args)
  {
    // Run unit tests first
    System.out.println("===== RUNNING UNIT TESTS =====\n");
    Vector1by2.unitTest();
    Matrix2by2.unitTest();
    System.out.println("===== UNIT TESTS COMPLETE =====\n");

    // use any file from the lib folder
    String pictureFile = "lib/beach.jpg";

    // Get an image, get 2d array of pixels, show a color of a pixel, and display the image
    Picture origImg = new Picture(pictureFile);
    Pixel[][] origPixels = origImg.getPixels2D();
    System.out.println(origPixels[0][0].getColor());
    origImg.explore();

    // Image #1 Using the original image and pixels, recolor an image by changing the RGB color of each Pixel
    Picture recoloredImg = reorderRGB(origImg);
    recoloredImg.explore();

    // Image #2 Using the original image and pixels, create a photographic negative of the image
    Picture negImg = negative(origImg);
    negImg.explore();

    // Image #3 Using the original image and pixels, create a grayscale version of the image
    Picture grayscaleImg = grayscale(origImg);
    grayscaleImg.explore();

    // Image #4 Using the original image and pixels, rotate it 180 degrees
    Picture upsidedownImage = rotate180(origImg);
    upsidedownImage.explore();

    // Image #5 Using the original image and pixels, rotate image 90
    Picture rotateImg = rotate90CCW(origImg);
    rotateImg.explore();

    // Image #6 Using the original image and pixels, rotate image -90
    Picture rotateImg2 = rotate90CW(origImg);
    rotateImg2.explore();

    // Final Image: Add a small image to a larger one
    String smallPictureFile = "lib2/balloon.png";
    Picture smallImg = new Picture(smallPictureFile);
    
    // Option 1: Plain paste
    Picture combined1 = pasteSmall(origImg, smallImg, 50, 100);
    combined1.explore();
    
    // Option 2: Blend with background removal
    Picture combined2 = blendSmall(origImg, smallImg, 50, 100);
    combined2.explore();
  }

  // ============ RECOLOR METHODS ============
  
  /**
   * Reorder RGB colors (change color)
   */
  public static Picture reorderRGB(Picture pic) {
    Picture result = new Picture(pic);
    Pixel[][] pixels = result.getPixels2D();
    for (int r = 0; r < pixels.length; r++) {
      for (int c = 0; c < pixels[0].length; c++) {
        Color col = pixels[r][c].getColor();
        int red = col.getRed();
        int green = col.getGreen();
        int blue = col.getBlue();
        // Reorder to BRG (blue, red, green)
        Color newCol = new Color(blue, red, green);
        pixels[r][c].setColor(newCol);
      }
    }
    return result;
  }

  /**
   * Create negative color
   */
  public static Picture negative(Picture pic) {
    Picture result = new Picture(pic);
    Pixel[][] pixels = result.getPixels2D();
    for (int r = 0; r < pixels.length; r++) {
      for (int c = 0; c < pixels[0].length; c++) {
        Color col = pixels[r][c].getColor();
        int red = 255 - col.getRed();
        int green = 255 - col.getGreen();
        int blue = 255 - col.getBlue();
        pixels[r][c].setColor(new Color(red, green, blue));
      }
    }
    return result;
  }

  /**
   * Create grayscale version
   */
  public static Picture grayscale(Picture pic) {
    Picture result = new Picture(pic);
    Pixel[][] pixels = result.getPixels2D();
    for (int r = 0; r < pixels.length; r++) {
      for (int c = 0; c < pixels[0].length; c++) {
        Color col = pixels[r][c].getColor();
        int avg = (col.getRed() + col.getGreen() + col.getBlue()) / 3;
        pixels[r][c].setColor(new Color(avg, avg, avg));
      }
    }
    return result;
  }

  // ============ ROTATION METHODS (Using Matrix Multiplication) ============
  
  /**
   * Generic rotation method using matrix transformation
   */
  private static Picture rotate(Picture pic, Matrix2by2 m) {
    int rows = pic.getHeight();
    int cols = pic.getWidth();
    Picture result = new Picture(rows, cols);
    Pixel[][] src = pic.getPixels2D();
    Pixel[][] dst = result.getPixels2D();

    double centerR = (rows - 1) / 2.0;
    double centerC = (cols - 1) / 2.0;

    // Set default background to white
    for (int r = 0; r < rows; r++) {
      for (int c = 0; c < cols; c++) {
        dst[r][c].setColor(Color.WHITE);
      }
    }

    // Apply rotation transformation
    for (int r = 0; r < rows; r++) {
      for (int c = 0; c < cols; c++) {
        // Shift to center origin
        double rr = r - centerR;
        double cc = c - centerC;

        // Apply matrix transformation
        Vector1by2 v = new Vector1by2(rr, cc);
        Vector1by2 vt = Vector1by2.multiply(v, m);

        // Shift back from center
        int newR = (int)Math.round(vt.getR() + centerR);
        int newC = (int)Math.round(vt.getC() + centerC);

        // Copy pixel if in bounds
        if (newR >= 0 && newR < rows && newC >= 0 && newC < cols) {
          dst[newR][newC].setColor(src[r][c].getColor());
        }
      }
    }
    return result;
  }

  /**
   * Rotate image 180 degrees using matrix multiplication
   */
  public static Picture rotate180(Picture pic) {
    return rotate(pic, Matrix2by2.rotation180());
  }

  /**
   * Rotate image 90 degrees counterclockwise using matrix multiplication
   */
  public static Picture rotate90CCW(Picture pic) {
    // For 90° CCW rotation, dimensions swap
    int originalHeight = pic.getHeight();
    int originalWidth = pic.getWidth();
    int newHeight = originalWidth;
    int newWidth = originalHeight;
    
    Picture result = new Picture(newHeight, newWidth);
    Pixel[][] src = pic.getPixels2D();
    Pixel[][] dst = result.getPixels2D();
    
    Matrix2by2 m = Matrix2by2.rotation90CCW();
    
    double centerR = (originalHeight - 1) / 2.0;
    double centerC = (originalWidth - 1) / 2.0;
    double newCenterR = (newHeight - 1) / 2.0;
    double newCenterC = (newWidth - 1) / 2.0;
    
    // Set default background to white
    for (int r = 0; r < newHeight; r++) {
      for (int c = 0; c < newWidth; c++) {
        dst[r][c].setColor(Color.WHITE);
      }
    }
    
    // Apply rotation transformation
    for (int r = 0; r < originalHeight; r++) {
      for (int c = 0; c < originalWidth; c++) {
        // Shift to center origin
        double rr = r - centerR;
        double cc = c - centerC;
        
        // Apply matrix transformation
        Vector1by2 v = new Vector1by2(rr, cc);
        Vector1by2 vt = Vector1by2.multiply(v, m);
        
        // Shift to new center
        int newR = (int)Math.round(vt.getR() + newCenterR);
        int newC = (int)Math.round(vt.getC() + newCenterC);
        
        // Copy pixel if in bounds
        if (newR >= 0 && newR < newHeight && newC >= 0 && newC < newWidth) {
          dst[newR][newC].setColor(src[r][c].getColor());
        }
      }
    }
    return result;
  }

  /**
   * Rotate image 90 degrees clockwise using matrix multiplication
   */
  public static Picture rotate90CW(Picture pic) {
    // For 90° CW rotation, dimensions swap
    int originalHeight = pic.getHeight();
    int originalWidth = pic.getWidth();
    int newHeight = originalWidth;
    int newWidth = originalHeight;
    
    Picture result = new Picture(newHeight, newWidth);
    Pixel[][] src = pic.getPixels2D();
    Pixel[][] dst = result.getPixels2D();
    
    Matrix2by2 m = Matrix2by2.rotation90CW();
    
    double centerR = (originalHeight - 1) / 2.0;
    double centerC = (originalWidth - 1) / 2.0;
    double newCenterR = (newHeight - 1) / 2.0;
    double newCenterC = (newWidth - 1) / 2.0;
    
    // Set default background to white
    for (int r = 0; r < newHeight; r++) {
      for (int c = 0; c < newWidth; c++) {
        dst[r][c].setColor(Color.WHITE);
      }
    }
    
    // Apply rotation transformation
    for (int r = 0; r < originalHeight; r++) {
      for (int c = 0; c < originalWidth; c++) {
        // Shift to center origin
        double rr = r - centerR;
        double cc = c - centerC;
        
        // Apply matrix transformation
        Vector1by2 v = new Vector1by2(rr, cc);
        Vector1by2 vt = Vector1by2.multiply(v, m);
        
        // Shift to new center
        int newR = (int)Math.round(vt.getR() + newCenterR);
        int newC = (int)Math.round(vt.getC() + newCenterC);
        
        // Copy pixel if in bounds
        if (newR >= 0 && newR < newHeight && newC >= 0 && newC < newWidth) {
          dst[newR][newC].setColor(src[r][c].getColor());
        }
      }
    }
    return result;
  }

  // ============ CUT AND PASTE METHODS ============
  
  /**
   * Paste small image onto large image (complete change to small colors)
   */
  public static Picture pasteSmall(Picture large, Picture small, int startRow, int startCol) {
    Picture result = new Picture(large);
    Pixel[][] big = result.getPixels2D();
    Pixel[][] sm = small.getPixels2D();

    for (int r = 0; r < sm.length; r++) {
      for (int c = 0; c < sm[0].length; c++) {
        int br = startRow + r;
        int bc = startCol + c;
        // Check bounds - must be non-negative and within array bounds
        if (br >= 0 && br < big.length && bc >= 0 && bc < big[0].length) {
          big[br][bc].setColor(sm[r][c].getColor());
        }
      }
    }
    return result;
  }

  /**
   * Blend small image with large image and remove small background
   */
  public static Picture blendSmall(Picture large, Picture small, int startRow, int startCol) {
    Picture result = new Picture(large);
    Pixel[][] big = result.getPixels2D();
    Pixel[][] sm = small.getPixels2D();
    
    // Threshold for background detection (white/light colors)
    int backgroundThreshold = 240;
    // Blending factor: 0.5 means 50% of each image
    double blendFactor = 0.5;

    for (int r = 0; r < sm.length; r++) {
      for (int c = 0; c < sm[0].length; c++) {
        int br = startRow + r;
        int bc = startCol + c;
        // Check bounds - must be non-negative and within array bounds
        if (br >= 0 && br < big.length && bc >= 0 && bc < big[0].length) {
          Pixel smallPixel = sm[r][c];
          int red = smallPixel.getRed();
          int green = smallPixel.getGreen();
          int blue = smallPixel.getBlue();
          
          // Check if pixel is background (white/light)
          // If all RGB values are above threshold, consider it background
          if (red > backgroundThreshold && green > backgroundThreshold && blue > backgroundThreshold) {
            // Skip this pixel - keep the large image's original color
            continue;
          } else {
            // Not background - blend the colors
            Pixel largePixel = big[br][bc];
            int blendedRed = (int) (largePixel.getRed() * (1 - blendFactor) + red * blendFactor);
            int blendedGreen = (int) (largePixel.getGreen() * (1 - blendFactor) + green * blendFactor);
            int blendedBlue = (int) (largePixel.getBlue() * (1 - blendFactor) + blue * blendFactor);
            big[br][bc].setColor(new Color(blendedRed, blendedGreen, blendedBlue));
          }
        }
      }
    }
    return result;
  }
}