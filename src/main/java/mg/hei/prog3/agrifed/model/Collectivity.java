package mg.hei.prog3.agrifed.model;

import java.time.LocalDate;

public class Collectivity {

    private String id;

    /** Numero unique attribue par la federation (fonctionnalite J). Null tant que non attribue. */
    private Integer number;

    /** Nom unique attribue par la federation (fonctionnalite J). Null tant que non attribue. */
    private String name;

    private String city;

    private String specialty;

    private LocalDate creationDate;

    public Collectivity() {
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public Integer getNumber() { return number; }
    public void setNumber(Integer number) { this.number = number; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getCity() { return city; }
    public void setCity(String city) { this.city = city; }

    public String getSpecialty() { return specialty; }
    public void setSpecialty(String specialty) { this.specialty = specialty; }

    public LocalDate getCreationDate() { return creationDate; }
    public void setCreationDate(LocalDate creationDate) { this.creationDate = creationDate; }
}
