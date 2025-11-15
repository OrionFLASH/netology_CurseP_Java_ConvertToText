package ru.netology.graphics.image;

/**
 * Класс для преобразования интенсивности цвета в символ
 * Реализует интерфейс TextColorSchema
 */
public class ColorSchema implements TextColorSchema {
    // Массив символов от самых тёмных к самым светлым
    // Для Windows можно использовать: {'#', '$', '@', '%', '*', '+', '-', ' '}
    private final char[] symbols = {'▇', '●', '◉', '◍', '◎', '○', '☉', '◌', '-'};

    /**
     * Преобразует значение интенсивности цвета (0-255) в соответствующий символ
     * @param color значение интенсивности от 0 (чёрный) до 255 (белый)
     * @return символ, соответствующий интенсивности цвета
     */
    @Override
    public char convert(int color) {
        // Нормализуем значение цвета к диапазону индексов массива символов
        // color может быть от 0 до 255, нужно преобразовать в индекс от 0 до symbols.length-1
        int index = (color * (symbols.length - 1)) / 255;
        return symbols[index];
    }
}

