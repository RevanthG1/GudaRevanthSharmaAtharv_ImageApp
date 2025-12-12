/*
 * ImageApp:
 * Single-window UI for image filters & transformations.
 * Uses your existing Picture, Pixel, Vector1by2, Matrix2by2 classes.
 */

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.image.BufferedImage;
import java.io.File;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JRadioButton;
import javax.swing.JSpinner;
import javax.swing.SpinnerNumberModel;
import javax.swing.ButtonGroup;
import javax.swing.SwingUtilities;

public class ImageApp {

  // Paths to image folders
  private static final String LARGE_FOLDER = "lib";
  private static final String SMALL_FOLDER = "lib2";

  // UI components
  private JFrame frame;
  private JLabel imageLabel;

  private JComboBox<String> largeImageCombo;
  private JComboBox<String> smallImageCombo;
  private JComboBox<String> largeRotationCombo;
  private JComboBox<String> smallRotationCombo;

  private JCheckBox largeGrayCheck;
  private JCheckBox largeNegativeCheck;
  private JCheckBox largeRecolorCheck;

  private JCheckBox useSmallCheck;
  private JCheckBox smallGrayCheck;
  private JCheckBox smallNegativeCheck;
  private JCheckBox smallRecolorCheck;

  private JRadioButton pasteRadio;
  private JRadioButton blendRadio;

  private JSpinner rowSpinner;
  private JSpinner colSpinner;

  // ===== MAIN =====
  public static void main(String[] args) {
    // Run unit tests first (same as before)
    System.out.println("===== RUNNING UNIT TESTS =====\n");
    Vector1by2.unitTest();
    Matrix2by2.unitTest();
    System.out.println("===== UNIT TESTS COMPLETE =====\n");

    SwingUtilities.invokeLater(() -> {
      ImageApp app = new ImageApp();
      app.createAndShowGUI();
    });
  }

  // ===== GUI SETUP =====
  private void createAndShowGUI() {
    frame = new JFrame("Image App");
    frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
    frame.setLayout(new BorderLayout());

    // --- Image display area ---
    imageLabel = new JLabel();
    imageLabel.setHorizontalAlignment(JLabel.CENTER);
    imageLabel.setVerticalAlignment(JLabel.CENTER);
    imageLabel.setPreferredSize(new Dimension(800, 600));
    frame.add(imageLabel, BorderLayout.CENTER);

    // --- Control panel ---
    JPanel controls = new JPanel();
    controls.setLayout(new BoxLayout(controls, BoxLayout.Y_AXIS));
    controls.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

    // Large image controls
    controls.add(buildLargeImagePanel());
    controls.add(Box.createVerticalStrut(8));

    // Small image controls
    controls.add(buildSmallImagePanel());
    controls.add(Box.createVerticalStrut(8));

    // Apply button
    JButton applyButton = new JButton("Apply / Refresh");
    applyButton.addActionListener(e -> updateImage());
    controls.add(applyButton);

    frame.add(controls, BorderLayout.EAST);

    // Initial image render
    updateImage();

    frame.pack();
    frame.setLocationRelativeTo(null);
    frame.setVisible(true);
  }

  private JPanel buildLargeImagePanel() {
    JPanel panel = new JPanel();
    panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
    panel.setBorder(BorderFactory.createTitledBorder("Large Image (Background)"));

    // Image selector
    List<String> largeImages = loadImageNames(LARGE_FOLDER);
    largeImageCombo = new JComboBox<>(largeImages.toArray(new String[0]));
    panel.add(new JLabel("Image from lib/:"));
    panel.add(largeImageCombo);

    panel.add(Box.createVerticalStrut(4));

    // Color options
    largeGrayCheck = new JCheckBox("Grayscale");
    largeNegativeCheck = new JCheckBox("Negative");
    largeRecolorCheck = new JCheckBox("Recolor (swap RGB)");

    panel.add(largeGrayCheck);
    panel.add(largeNegativeCheck);
    panel.add(largeRecolorCheck);

    panel.add(Box.createVerticalStrut(4));

    // Rotation
    panel.add(new JLabel("Rotation:"));
    largeRotationCombo = new JComboBox<>(new String[] {
      "0° (none)",
      "90° CW",
      "90° CCW",
      "180°"
    });
    panel.add(largeRotationCombo);

    return panel;
  }

  private JPanel buildSmallImagePanel() {
    JPanel panel = new JPanel();
    panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
    panel.setBorder(BorderFactory.createTitledBorder("Small Image (Overlay)"));

    useSmallCheck = new JCheckBox("Enable small image");
    useSmallCheck.setSelected(true);
    panel.add(useSmallCheck);

    panel.add(Box.createVerticalStrut(4));

    // Image selector
    List<String> smallImages = loadImageNames(SMALL_FOLDER);
    smallImageCombo = new JComboBox<>(smallImages.toArray(new String[0]));
    panel.add(new JLabel("Image from lib2/:"));
    panel.add(smallImageCombo);

    panel.add(Box.createVerticalStrut(4));

    // Color options for small image
    smallGrayCheck = new JCheckBox("Grayscale small");
    smallNegativeCheck = new JCheckBox("Negative small");
    smallRecolorCheck = new JCheckBox("Recolor small (swap RGB)");
    panel.add(smallGrayCheck);
    panel.add(smallNegativeCheck);
    panel.add(smallRecolorCheck);

    panel.add(Box.createVerticalStrut(4));

    // Rotation for small image
    panel.add(new JLabel("Small rotation:"));
    smallRotationCombo = new JComboBox<>(new String[] {
      "0° (none)",
      "90° CW",
      "90° CCW",
      "180°"
    });
    panel.add(smallRotationCombo);

    panel.add(Box.createVerticalStrut(4));

    // Position
    panel.add(new JLabel("Position row / col:"));
    rowSpinner = new JSpinner(new SpinnerNumberModel(50, 0, 2000, 10));
    colSpinner = new JSpinner(new SpinnerNumberModel(100, 0, 2000, 10));

    JPanel posPanel = new JPanel();
    posPanel.add(new JLabel("row:"));
    posPanel.add(rowSpinner);
    posPanel.add(new JLabel("col:"));
    posPanel.add(colSpinner);
    panel.add(posPanel);

    panel.add(Box.createVerticalStrut(4));

    // Paste vs blend
    pasteRadio = new JRadioButton("Paste", true);
    blendRadio = new JRadioButton("Blend (remove background)");
    ButtonGroup group = new ButtonGroup();
    group.add(pasteRadio);
    group.add(blendRadio);

    panel.add(pasteRadio);
    panel.add(blendRadio);

    return panel;
  }

  // Load image filenames from folder (jpg/png/gif)
  private List<String> loadImageNames(String folder) {
    File dir = new File(folder);
    String[] names = dir.list((d, name) -> {
      String lower = name.toLowerCase();
      return lower.endsWith(".jpg") || lower.endsWith(".jpeg")
          || lower.endsWith(".png") || lower.endsWith(".gif");
    });

    if (names == null || names.length == 0) {
      // Fallback so UI still works even if folder is empty
      if (folder.equals(LARGE_FOLDER)) {
        return Arrays.asList("beach.jpg");
      } else {
        return Arrays.asList("balloon.png");
      }
    }

    return Arrays.stream(names).sorted().collect(Collectors.toList());
  }

  // ===== IMAGE PIPELINE =====

  private void updateImage() {
    // 1. Load original large image
    String largeName = (String) largeImageCombo.getSelectedItem();
    Picture largeOriginal = new Picture(LARGE_FOLDER + "/" + largeName);
    Picture largeWorking = new Picture(largeOriginal);

    // 2. Apply color transforms to large
    if (largeRecolorCheck.isSelected()) {
      largeWorking = reorderRGB(largeWorking);
    }
    if (largeGrayCheck.isSelected()) {
      largeWorking = grayscale(largeWorking);
    }
    if (largeNegativeCheck.isSelected()) {
      largeWorking = negative(largeWorking);
    }

    // 3. Rotate large
    String largeRotChoice = (String) largeRotationCombo.getSelectedItem();
    if ("90° CW".equals(largeRotChoice)) {
      largeWorking = rotate90CW(largeWorking);
    } else if ("90° CCW".equals(largeRotChoice)) {
      largeWorking = rotate90CCW(largeWorking);
    } else if ("180°".equals(largeRotChoice)) {
      largeWorking = rotate180(largeWorking);
    }

    // 4. Handle small image overlay if enabled
    if (useSmallCheck.isSelected()) {
      String smallName = (String) smallImageCombo.getSelectedItem();
      Picture smallOriginal = new Picture(SMALL_FOLDER + "/" + smallName);
      Picture smallWorking = new Picture(smallOriginal);

      // Color transforms on small
      if (smallRecolorCheck.isSelected()) {
        smallWorking = reorderRGB(smallWorking);
      }
      if (smallGrayCheck.isSelected()) {
        smallWorking = grayscale(smallWorking);
      }
      if (smallNegativeCheck.isSelected()) {
        smallWorking = negative(smallWorking);
      }

      // Rotation on small
      String smallRotChoice = (String) smallRotationCombo.getSelectedItem();
      if ("90° CW".equals(smallRotChoice)) {
        smallWorking = rotate90CW(smallWorking);
      } else if ("90° CCW".equals(smallRotChoice)) {
        smallWorking = rotate90CCW(smallWorking);
      } else if ("180°".equals(smallRotChoice)) {
        smallWorking = rotate180(smallWorking);
      }

      int startRow = (Integer) rowSpinner.getValue();
      int startCol = (Integer) colSpinner.getValue();

      if (blendRadio.isSelected()) {
        largeWorking = blendSmall(largeWorking, smallWorking, startRow, startCol);
      } else {
        largeWorking = pasteSmall(largeWorking, smallWorking, startRow, startCol);
      }
    }

    // 5. Display the final Picture in the label
    BufferedImage img = largeWorking.getBufferedImage();
    imageLabel.setIcon(new ImageIcon(img));
    imageLabel.revalidate();
    frame.pack();
  }

  // ====== YOUR EXISTING METHODS (unchanged behavior) ======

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

  // ============ ROTATION METHODS ============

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
        double rr = r - centerR;
        double cc = c - centerC;

        Vector1by2 v = new Vector1by2(rr, cc);
        Vector1by2 vt = Vector1by2.multiply(v, m);

        int newR = (int) Math.round(vt.getR() + centerR);
        int newC = (int) Math.round(vt.getC() + centerC);

        if (newR >= 0 && newR < rows && newC >= 0 && newC < cols) {
          dst[newR][newC].setColor(src[r][c].getColor());
        }
      }
    }
    return result;
  }

  public static Picture rotate180(Picture pic) {
    return rotate(pic, Matrix2by2.rotation180());
  }

  public static Picture rotate90CCW(Picture pic) {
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

    for (int r = 0; r < newHeight; r++) {
      for (int c = 0; c < newWidth; c++) {
        dst[r][c].setColor(Color.WHITE);
      }
    }

    for (int r = 0; r < originalHeight; r++) {
      for (int c = 0; c < originalWidth; c++) {
        double rr = r - centerR;
        double cc = c - centerC;
        Vector1by2 v = new Vector1by2(rr, cc);
        Vector1by2 vt = Vector1by2.multiply(v, m);

        int newR = (int) Math.round(vt.getR() + newCenterR);
        int newC = (int) Math.round(vt.getC() + newCenterC);

        if (newR >= 0 && newR < newHeight && newC >= 0 && newC < newWidth) {
          dst[newR][newC].setColor(src[r][c].getColor());
        }
      }
    }
    return result;
  }

  public static Picture rotate90CW(Picture pic) {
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

    for (int r = 0; r < newHeight; r++) {
      for (int c = 0; c < newWidth; c++) {
        dst[r][c].setColor(Color.WHITE);
      }
    }

    for (int r = 0; r < originalHeight; r++) {
      for (int c = 0; c < originalWidth; c++) {
        double rr = r - centerR;
        double cc = c - centerC;
        Vector1by2 v = new Vector1by2(rr, cc);
        Vector1by2 vt = Vector1by2.multiply(v, m);

        int newR = (int) Math.round(vt.getR() + newCenterR);
        int newC = (int) Math.round(vt.getC() + newCenterC);

        if (newR >= 0 && newR < newHeight && newC >= 0 && newC < newWidth) {
          dst[newR][newC].setColor(src[r][c].getColor());
        }
      }
    }
    return result;
  }

  // ============ CUT AND PASTE METHODS ============

  public static Picture pasteSmall(Picture large, Picture small, int startRow, int startCol) {
    Picture result = new Picture(large);
    Pixel[][] big = result.getPixels2D();
    Pixel[][] sm = small.getPixels2D();

    for (int r = 0; r < sm.length; r++) {
      for (int c = 0; c < sm[0].length; c++) {
        int br = startRow + r;
        int bc = startCol + c;
        if (br >= 0 && br < big.length && bc >= 0 && bc < big[0].length) {
          big[br][bc].setColor(sm[r][c].getColor());
        }
      }
    }
    return result;
  }

  public static Picture blendSmall(Picture large, Picture small, int startRow, int startCol) {
    Picture result = new Picture(large);
    Pixel[][] big = result.getPixels2D();
    Pixel[][] sm = small.getPixels2D();

    int backgroundThreshold = 240;
    double blendFactor = 0.5;

    for (int r = 0; r < sm.length; r++) {
      for (int c = 0; c < sm[0].length; c++) {
        int br = startRow + r;
        int bc = startCol + c;
        if (br >= 0 && br < big.length && bc >= 0 && bc < big[0].length) {
          Pixel smallPixel = sm[r][c];
          int red = smallPixel.getRed();
          int green = smallPixel.getGreen();
          int blue = smallPixel.getBlue();

          if (red > backgroundThreshold && green > backgroundThreshold && blue > backgroundThreshold) {
            // background: keep big pixel
            continue;
          } else {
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
