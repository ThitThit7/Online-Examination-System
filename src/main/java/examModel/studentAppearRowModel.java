package examModel;

import java.sql.Date;

public class studentAppearRowModel {
    private final int no;
    private final String name;
    private final String email;
    private final Date dateOfBirth;

    public studentAppearRowModel(int no, String name, String email, Date dateOfBirth) {
        this.no = no;
        this.name = name;
        this.email = email;
        this.dateOfBirth = dateOfBirth;
    }

    public int getNo() {
        return no;
    }

    public String getName() {
        return name;
    }

    public String getEmail() {
        return email;
    }

    public Date getDateOfBirth() {
        return dateOfBirth;
    }
}
