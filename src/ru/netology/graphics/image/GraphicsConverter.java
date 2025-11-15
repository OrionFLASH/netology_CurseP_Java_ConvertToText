package ru.netology.graphics.image;

import java.awt.*;
import java.awt.image.BufferedImage;
import java.awt.image.WritableRaster;
import java.io.IOException;
import java.net.URL;

import javax.imageio.ImageIO;

/**
 * Класс для конвертации изображений в текстовую графику
 * Реализует интерфейс TextGraphicsConverter
 */
public class GraphicsConverter implements TextGraphicsConverter {
    // Максимальная ширина результирующего изображения
    private int maxWidth = Integer.MAX_VALUE;
    
    // Максимальная высота результирующего изображения
    private int maxHeight = Integer.MAX_VALUE;
    
    // Максимально допустимое соотношение сторон
    private double maxRatio = Double.MAX_VALUE;
    
    // Цветовая схема для преобразования цвета в символ
    private TextColorSchema schema = new ColorSchema();

    @Override
    public void setMaxWidth(int width) {
        this.maxWidth = width;
    }

    @Override
    public void setMaxHeight(int height) {
        this.maxHeight = height;
    }

    @Override
    public void setMaxRatio(double maxRatio) {
        this.maxRatio = maxRatio;
    }

    @Override
    public void setTextColorSchema(TextColorSchema schema) {
        this.schema = schema;
    }

    @Override
    public String convert(String url) throws IOException, BadImageSizeException {
        // Скачиваем картинку из интернета
        BufferedImage img = ImageIO.read(new URL(url));

        // Получаем размеры исходного изображения
        int originalWidth = img.getWidth();
        int originalHeight = img.getHeight();
        
        // Вычисляем соотношение сторон (берём максимальное из width/height и height/width)
        double ratio = Math.max(
            (double) originalWidth / originalHeight,
            (double) originalHeight / originalWidth
        );
        
        // Проверяем максимально допустимое соотношение сторон
        if (ratio > maxRatio) {
            throw new BadImageSizeException(ratio, maxRatio);
        }

        // Вычисляем новые размеры с учётом максимальных ограничений
        // Вычисляем масштаб для ширины и высоты отдельно
        double widthScale = 1.0;
        double heightScale = 1.0;
        
        if (originalWidth > maxWidth) {
            widthScale = (double) maxWidth / originalWidth;
        }
        
        if (originalHeight > maxHeight) {
            heightScale = (double) maxHeight / originalHeight;
        }
        
        // Берём минимальный масштаб, чтобы соблюсти оба ограничения
        double scale = Math.min(widthScale, heightScale);
        
        // Вычисляем новые размеры с учётом масштаба
        int newWidth = (int) (originalWidth * scale);
        int newHeight = (int) (originalHeight * scale);

        // Масштабируем изображение
        Image scaledImage = img.getScaledInstance(newWidth, newHeight, BufferedImage.SCALE_SMOOTH);

        // Создаём чёрно-белое изображение
        BufferedImage bwImg = new BufferedImage(newWidth, newHeight, BufferedImage.TYPE_BYTE_GRAY);
        Graphics2D graphics = bwImg.createGraphics();
        graphics.drawImage(scaledImage, 0, 0, null);

        // Получаем растр для работы с пикселями
        WritableRaster bwRaster = bwImg.getRaster();
        
        // Массив для хранения символов
        char[][] chars = new char[newHeight][newWidth * 2]; // умножаем на 2, чтобы изображение не было узким
        
        // Массив для получения цвета пикселя (переиспользуем один и тот же)
        int[] pixel = new int[3];

        // Проходим по всем пикселям изображения
        for (int h = 0; h < newHeight; h++) {
            for (int w = 0; w < newWidth; w++) {
                // Получаем интенсивность белого пикселя (0-255)
                int color = bwRaster.getPixel(w, h, pixel)[0];
                
                // Преобразуем цвет в символ
                char c = schema.convert(color);
                
                // Записываем символ дважды (чтобы изображение не было узким)
                chars[h][w * 2] = c;
                chars[h][w * 2 + 1] = c;
            }
        }

        // Собираем все символы в одну строку
        StringBuilder result = new StringBuilder();
        for (int h = 0; h < newHeight; h++) {
            for (int w = 0; w < newWidth * 2; w++) {
                result.append(chars[h][w]);
            }
            // Добавляем перенос строки после каждой строки изображения
            if (h < newHeight - 1) {
                result.append('\n');
            }
        }

        return result.toString();
    }
}

