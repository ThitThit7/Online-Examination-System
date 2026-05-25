package examModel;

public class courseModel {
    int id;
    String name;

    public courseModel(int id, String name) {
        this.id = id;
        this.name = name;
    }

    public courseModel(String name) {
        this.name = name;
    }

    public courseModel() {}

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    @Override
    public String toString(){
        return name;
    }
}
