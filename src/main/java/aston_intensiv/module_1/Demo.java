package aston_intensiv.module_1;

public class Demo {
    public static void main(String[] args) {

        CustomHashMap<String, Integer> customHashMap = new CustomHashMap<>(16, CustomHashMap.DEFAULT_LOAD_FACTOR);
        customHashMap.put("Key-1", 1);
        customHashMap.put("Key-2", 2);
        customHashMap.put("Key-3", 3);
        customHashMap.put("Key-4", 4);
        customHashMap.put("Key-5", 5);
        customHashMap.put("Key-6", 6);
        customHashMap.put("Key-7", 7);
        customHashMap.put("Key-8", 8);
        customHashMap.put("Key-9", 9);
        customHashMap.put("Key-10", 10);
        customHashMap.put("Key-11", 11);

        System.out.println("Проверка элементов по ключу до переполнения");
        System.out.println(customHashMap.get("Key-1"));
        System.out.println(customHashMap.get("Key-5"));

        customHashMap.put("Key-12", 12);
        customHashMap.put("Key-13", 13);

        System.out.println("Проверка элементов по ключу после переполнения");
        System.out.println(customHashMap.get("Key-1"));
        System.out.println(customHashMap.get("Key-5"));
        System.out.println(customHashMap.get("Key-13"));

        System.out.println("Проверка после удаления элемента");
        System.out.println(customHashMap.remove("Key-13"));
        System.out.println(customHashMap.get("Key-13"));
        System.out.println(customHashMap.size());

        System.out.println("Проверка замены значения по существующему ключу");
        System.out.println(customHashMap.get("Key-1"));
        customHashMap.put("Key-1", 10);
        System.out.println(customHashMap.get("Key-1"));
    }
}
