
public class Main {
    public static void main(String[] args) {
        MyHashMap<String, Integer> map = new MyHashMap<>();

        map.put("bottle of water", 1);
        map.put("milky way", 2);
        map.put("lemon", 3);

        System.out.println("Количество пар ключ-значение: " + map.size());
        System.out.println("Значение по ключу lemon: " + map.get("lemon"));

        map.put("lemon", 10);
        System.out.println("Обновленное значение по ключу lemon: " + map.get("lemon"));

        map.remove("milky way");
        System.out.println("После удаления количество пар ключ-значение: " + map.size());

        map.put(null, 5);
        System.out.println("После добавления количество пар ключ-значение: " + map.size());
        System.out.println("Значение по ключу null: " + map.get(null));

    }

}