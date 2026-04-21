import javax.imageio.ImageIO;
import java.awt.Color;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;

public class ImageEdgeDetector {

    // 調整閾值 (0.0 ~ 1.0)，數值越高，邊緣線條越乾淨，但細節越少
    private static final double THRESHOLD = 0.15;

    public static void main(String[] args) {
        String inputPath = "OIP.jpg"; // 請確保你的圖片檔名與路徑正確
        String outputPath = "egret_edge_white.png";

        try {
            // 1. 讀取圖片
            File inputFile = new File(inputPath);
            BufferedImage originalImage = ImageIO.read(inputFile);
            int width = originalImage.getWidth();
            int height = originalImage.getHeight();

            // 準備儲存梯度強度的陣列
            double[][] gradientMap = new double[width][height];
            double maxGradient = 0;

            // 2. 計算邊緣訊號 (根據公式 Ix 和 Iy)
            // 避開最外圈像素防止越界 (x-1, x+1)
            for (int x = 1; x < width - 1; x++) {
                for (int y = 1; y < height - 1; y++) {
                    
                    // 獲取上下左右像素的灰階值
                    double f_x_plus_1 = getGrayscale(originalImage.getRGB(x + 1, y));
                    double f_x_minus_1 = getGrayscale(originalImage.getRGB(x - 1, y));
                    double f_y_plus_1 = getGrayscale(originalImage.getRGB(x, y + 1));
                    double f_y_minus_1 = getGrayscale(originalImage.getRGB(x, y - 1));

                    // 公式：Ix ≈ [f(x+1, y) - f(x-1, y)] / 2
                    double ix = (f_x_plus_1 - f_x_minus_1) / 2.0;
                    
                    // 公式：Iy ≈ [f(x, y+1) - f(x, y-1)] / 2
                    double iy = (f_y_plus_1 - f_y_minus_1) / 2.0;

                    // 計算梯度強度 (Magnitude)
                    double magnitude = Math.sqrt(ix * ix + iy * iy);
                    gradientMap[x][y] = magnitude;

                    // 記錄最大值以便進行正規化
                    if (magnitude > maxGradient) {
                        maxGradient = magnitude;
                    }
                }
            }

            // 3. 輸出結果圖 (將訊號轉為白色)
            BufferedImage outputImage = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);
            int white = Color.WHITE.getRGB();
            int black = Color.BLACK.getRGB();

            for (int x = 0; x < width; x++) {
                for (int y = 0; y < height; y++) {
                    // 正規化目前的強度 (0.0 到 1.0)
                    double normalized = (maxGradient == 0) ? 0 : gradientMap[x][y] / maxGradient;

                    // 判斷是否超過閾值，是則繪製白色邊緣
                    if (normalized > THRESHOLD) {
                        outputImage.setRGB(x, y, white);
                    } else {
                        outputImage.setRGB(x, y, black);
                    }
                }
            }

            // 4. 儲存檔案
            ImageIO.write(outputImage, "png", new File(outputPath));
            System.out.println("處理完成！邊緣圖已儲存至: " + outputPath);

        } catch (IOException e) {
            System.out.println("錯誤：找不到檔案或無法讀取圖片。");
            e.printStackTrace();
        }
    }

    /**
     * 將 RGB 像素轉換為灰階值的輔助方法
     */
    private static double getGrayscale(int rgb) {
        Color color = new Color(rgb);
        // 使用亮度公式 (Luminance): 0.299R + 0.587G + 0.114B
        return 0.299 * color.getRed() + 0.587 * color.getGreen() + 0.114 * color.getBlue();
    }
}