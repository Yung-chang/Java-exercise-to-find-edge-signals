import javax.imageio.ImageIO;
import java.awt.Color;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;

public class ZebraEdgeWhite {

    public static void main(String[] args) {
        try {
            // 1. 讀取斑馬圖片
            File inputFile = new File("zebra.png"); // 請確保檔案名稱正確
            BufferedImage img = ImageIO.read(inputFile);
            int width = img.getWidth();
            int height = img.getHeight();

            // 準備儲存結果的陣列
            double[][] edges = new double[width][height];
            double maxG = 0;

            // 2. 計算梯度 (基於公式 I_x, I_y)
            for (int x = 1; x < width - 1; x++) {
                for (int y = 1; y < height - 1; y++) {
                    // 獲取灰階值 (使用標準亮度公式)
                    double f_x_plus_1 = getGray(img.getRGB(x + 1, y));
                    double f_x_minus_1 = getGray(img.getRGB(x - 1, y));
                    double f_y_plus_1 = getGray(img.getRGB(x, y + 1));
                    double f_y_minus_1 = getGray(img.getRGB(x, y - 1));

                    // 應用公式：Ix ≈ [f(x+1,y) - f(x-1,y)] / 2
                    double ix = (f_x_plus_1 - f_x_minus_1) / 2.0;
                    // 應用公式：Iy ≈ [f(x,y+1) - f(x,y-1)] / 2
                    double iy = (f_y_plus_1 - f_y_minus_1) / 2.0;

                    // 計算梯度幅值
                    edges[x][y] = Math.sqrt(ix * ix + iy * iy);
                    if (edges[x][y] > maxG) maxG = edges[x][y];
                }
            }

            // 3. 將結果轉回圖片並更換顏色為白色
            // 使用 TYPE_INT_RGB 以支援彩色控制
            BufferedImage outputImg = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);
            
            // 定義閾值 (0.0 ~ 1.0)。您可以調整此值以獲得最佳效果。
            double threshold = 0.15; // 稍微提高閾值以獲得更清晰的線條

            // 定義顏色
            int white = Color.WHITE.getRGB();
            int black = Color.BLACK.getRGB();

            for (int x = 0; x < width; x++) {
                for (int y = 0; y < height; y++) {
                    // 正規化強度
                    double normalizedIntensity = (maxG == 0) ? 0 : edges[x][y] / maxG;
                    
                    if (normalizedIntensity > threshold) {
                        // 訊號強度超過閾值，將該像素點設為純白色
                        outputImg.setRGB(x, y, white);
                    } else {
                        // 否則設為純黑色（背景）
                        outputImg.setRGB(x, y, black);
                    }
                }
            }

            // 4. 儲存結果
            ImageIO.write(outputImg, "png", new File("zebra_edges_white.png"));
            System.out.println("邊緣偵測（白色版）完成，結果已存為 zebra_edges_white.png");

        } catch (IOException e) {
            System.err.println("讀取或寫入檔案時發生錯誤。請確保 'zebra.png' 存在於正確目錄下。");
            e.printStackTrace();
        }
    }

    // 輔助方法：將 RGB 轉為灰階亮度值
    private static double getGray(int rgb) {
        int r = (rgb >> 16) & 0xFF;
        int g = (rgb >> 8) & 0xFF;
        int b = rgb & 0xFF;
        return 0.299 * r + 0.587 * g + 0.114 * b; // 使用標準亮度公式
    }
}