package com.netology;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import java.io.FileWriter;
import java.io.IOException;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.List;

import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;

/**
 * Главный класс приложения для конвертации XML файла в JSON
 */
public class Main {
    /**
     * Точка входа в приложение
     * 
     * @param args аргументы командной строки
     */
    public static void main(String[] args) {
        // Парсинг XML файла и получение списка сотрудников
        List<Employee> list = parseXML("data.xml");
        
        // Преобразование списка сотрудников в JSON строку
        String json = listToJson(list);
        
        // Запись JSON строки в файл
        writeString(json, "data2.json");
    }

    /**
     * Метод для парсинга XML файла и преобразования его в список объектов Employee
     * 
     * @param fileName имя файла для чтения
     * @return список объектов Employee
     */
    private static List<Employee> parseXML(String fileName) {
        List<Employee> employees = new ArrayList<>();
        
        try {
            // Создание фабрики для построения парсера документов
            DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
            DocumentBuilder builder = factory.newDocumentBuilder();
            
            // Парсинг XML файла и получение объекта Document
            Document document = builder.parse(fileName);
            
            // Получение корневого узла документа
            Node root = document.getDocumentElement();
            
            // Получение списка всех дочерних узлов корневого элемента
            NodeList nodeList = root.getChildNodes();
            
            // Проход по всем узлам
            for (int i = 0; i < nodeList.getLength(); i++) {
                Node node = nodeList.item(i);
                
                // Проверка, что узел является элементом (не текстовым узлом)
                if (node.getNodeType() == Node.ELEMENT_NODE) {
                    Element element = (Element) node;
                    
                    // Извлечение значений из элементов XML
                    long id = Long.parseLong(getTagValue("id", element));
                    String firstName = getTagValue("firstName", element);
                    String lastName = getTagValue("lastName", element);
                    String country = getTagValue("country", element);
                    int age = Integer.parseInt(getTagValue("age", element));
                    
                    // Создание объекта Employee и добавление в список
                    Employee employee = new Employee(id, firstName, lastName, country, age);
                    employees.add(employee);
                }
            }
        } catch (Exception e) {
            System.err.println("Ошибка при чтении XML файла: " + e.getMessage());
            e.printStackTrace();
        }
        
        return employees;
    }

    /**
     * Вспомогательный метод для получения значения тега из элемента XML
     * 
     * @param tag имя тега
     * @param element элемент XML
     * @return значение тега
     */
    private static String getTagValue(String tag, Element element) {
        NodeList nodeList = element.getElementsByTagName(tag).item(0).getChildNodes();
        Node node = nodeList.item(0);
        return node.getNodeValue();
    }

    /**
     * Метод для преобразования списка объектов Employee в JSON строку
     * 
     * @param list список объектов Employee
     * @return JSON строка
     */
    private static String listToJson(List<Employee> list) {
        // Создание экземпляра Gson с красивым форматированием
        GsonBuilder builder = new GsonBuilder();
        Gson gson = builder.create();
        
        // Определение типа списка для корректной сериализации
        Type listType = new TypeToken<List<Employee>>() {}.getType();
        
        // Преобразование списка в JSON строку
        return gson.toJson(list, listType);
    }

    /**
     * Метод для записи строки в файл
     * 
     * @param json JSON строка для записи
     * @param fileName имя файла для записи
     */
    private static void writeString(String json, String fileName) {
        try (FileWriter writer = new FileWriter(fileName)) {
            writer.write(json);
            System.out.println("JSON файл успешно создан: " + fileName);
        } catch (IOException e) {
            System.err.println("Ошибка при записи в файл: " + e.getMessage());
            e.printStackTrace();
        }
    }
}

