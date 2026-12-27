package org.example;
import javazoom.jl.player.Player;
import java.io.*;
import java.net.URI;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.List;

public class Main {
    public static void main(String[] args) {
        String inputFile = "links.txt"; // имя текстового файла с исходными данными
        try {
            // считываем все строки из файла
            List<String> lines = Files.readAllLines(Paths.get(inputFile));
            // разбиваем первую строку по пробелу
            String[] imageParts = lines.get(0).trim().split(" ");
            String imageUrl = imageParts[0];
            String imagePath = imageParts[1];
            // разбиваем вторую строку по пробелу
            String[] musicParts = lines.get(1).trim().split(" ");
            String musicUrl = musicParts[0];
            String musicPath = musicParts[1];
            // создаем поток для скачивания изображения
            Thread imageThread = new Thread(() -> {
                try {
                    System.out.println("Началось скачивание картинки...");
                    downloadFile(imageUrl, imagePath);
                    System.out.println("Картинка: " + imagePath);
                }
                catch (IOException e) {
                    System.err.println("Ошибка при скачивании картинки: " + e.getMessage());
                }
            });
            // создаем поток для скачивания музыки
            Thread musicThread = new Thread(() -> {
                try {
                    System.out.println("Началось скачивание mp3-файла...");
                    downloadFile(musicUrl, musicPath);
                    System.out.println("mp3-файл: " + musicPath);
                } 
                catch (IOException e) {
                    System.err.println("Ошибка при скачивании mp3-файла: " + e.getMessage());
                }
            });
            // запускаем оба потока одновременно
            imageThread.start();
            musicThread.start();
            // ждем, пока поток скачивания музыки полностью завершит свою работу, прежде чем включать звук
            musicThread.join();
            // воспроизводим музыку
            System.out.println("Запуск воспроизведения MP3...");
            playMp3(musicPath);
        }
        catch (FileNotFoundException e) {
            System.err.println("Ошибка: файл с исходными данными не найден");
        }
        catch (ArrayIndexOutOfBoundsException e) {
            System.err.println("Ошибка формата файла");
        }
        catch (IOException e) {
            System.err.println("Ошибка при чтении файла: " + e.getMessage());
        }
        catch (InterruptedException e) {
            System.err.println("Работа потока была прервана: " + e.getMessage());
        }
    }
    // метод для скачивания любого файла по прямой ссылке и сохранения по указанному пути
    public static void downloadFile(String urlString, String savePath) throws IOException {
        URL url = URI.create(urlString).toURL();
        var connection = url.openConnection();
        connection.setRequestProperty("User-Agent", "Mozilla/5.0"); // маскировка под браузер
        File targetFile = new File(savePath);
        // побайтовое копирование данных из интернета в файл на диске
        try (BufferedInputStream in = new BufferedInputStream(connection.getInputStream());
             FileOutputStream fout = new FileOutputStream(targetFile)) {
            byte[] buffer = new byte[1024]; // буфер на 1 КБ
            int bytesRead;
            while ((bytesRead = in.read(buffer, 0, 1024)) != -1) {
                fout.write(buffer, 0, bytesRead);
            }
        }
    }
    // метод для программного воспроизведения музыки
    public static void playMp3(String filePath) {
        try (FileInputStream fis = new FileInputStream(filePath);
             BufferedInputStream bis = new BufferedInputStream(fis)) {
            Player player = new Player(bis); // создаем плеер JLayer
            player.play(); // запускаем воспроизведение
            System.out.println("Воспроизведение завершено.");
        }
        catch (Exception e) {
            System.err.println("Ошибка при воспроизведении аудиофайла: " + e.getMessage());
        }
    }
}
