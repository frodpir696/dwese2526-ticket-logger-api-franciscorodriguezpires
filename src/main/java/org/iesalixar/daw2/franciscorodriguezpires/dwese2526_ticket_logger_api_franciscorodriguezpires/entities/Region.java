    package org.iesalixar.daw2.franciscorodriguezpires.dwese2526_ticket_logger_api_franciscorodriguezpires.entities;

    import jakarta.persistence.*;
    import lombok.*;

    import java.util.ArrayList;
    import java.util.List;

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Entity
    @Table(name = "regions")
    public class Region {

        @Id
        @GeneratedValue(strategy = GenerationType.IDENTITY)
        private Long id;

        @Column(name = "code", nullable = false, length = 2)
        private String code;

        @Column(name = "name", nullable = false, length = 100)
        private String name;

        @OneToMany(
                mappedBy = "region",
                fetch = FetchType.LAZY,
                cascade = {CascadeType.ALL},
                orphanRemoval = false
        )
        @ToString.Exclude
        @EqualsAndHashCode.Exclude
        private List<Province> provinces = new ArrayList<>();

        public Region(String code, String name) {
            this.code = code;
            this.name = name;
        }
    }