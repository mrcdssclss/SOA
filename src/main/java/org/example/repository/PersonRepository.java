package org.example.repository;

import org.springframework.stereotype.Component;
import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import javax.persistence.criteria.CriteriaBuilder;
import javax.persistence.criteria.CriteriaQuery;
import javax.persistence.criteria.Order;
import javax.persistence.criteria.Path;
import javax.persistence.criteria.Predicate;
import javax.persistence.criteria.Root;
import org.example.model.EyeColor;
import org.example.model.Person;
import org.example.service.PeopleQuery;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

@Component
public class PersonRepository {

    @PersistenceContext
    private EntityManager entityManager;

    public void save(Person person) {
        entityManager.persist(person);
    }

    public Person findById(Integer id) {
        return entityManager.find(Person.class, id);
    }

    public void delete(Person person) {
        entityManager.remove(person);
    }

    public Person findWithMinEyeColor() {
        List<Person> people = entityManager.createQuery(
                        "SELECT p FROM Person p ORDER BY p.eyeColor ASC, p.id ASC",
                        Person.class)
                .setMaxResults(1)
                .getResultList();

        return people.isEmpty() ? null : people.get(0);
    }

    public Person findWithMaxId() {
        List<Person> people = entityManager.createQuery(
                        "SELECT p FROM Person p ORDER BY p.id DESC",
                        Person.class)
                .setMaxResults(1)
                .getResultList();

        return people.isEmpty() ? null : people.get(0);
    }

    public long countEyeColorsGreater(EyeColor color) {
        List<EyeColor> colors = new ArrayList<>();
        for (EyeColor value : EyeColor.values()) {
            if (value.ordinal() > color.ordinal()) {
                colors.add(value);
            }
        }
        if (colors.isEmpty()) {
            return 0;
        }

        return entityManager.createQuery(
                        "SELECT COUNT(p) FROM Person p WHERE p.eyeColor IN :colors",
                        Long.class)
                .setParameter("colors", colors)
                .getSingleResult();
    }

    public List<Person> findAll(PeopleQuery options) {
        CriteriaBuilder builder = entityManager.getCriteriaBuilder();
        CriteriaQuery<Person> criteria = builder.createQuery(Person.class);
        Root<Person> person = criteria.from(Person.class);

        List<Predicate> predicates = new ArrayList<>();

        for (String name : options.getNameFilters()) {
            String value = "%" + escapeLike(name.toLowerCase(Locale.ROOT)) + "%";
            predicates.add(builder.like(
                    builder.lower(person.get("name")), value, '\\'));
        }

        options.getFilters().forEach((field, value) -> {
            Path<?> path = fieldPath(person, field);
            if (value == null) {
                predicates.add(builder.isNull(path));
            } else {
                predicates.add(builder.equal(path, value));
            }
        });

        List<Order> orders = new ArrayList<>();

        for (int i = 0; i < options.getSortFields().size(); i++) {
            String field = options.getSortFields().get(i);
            Path<?> path = fieldPath(person, field);

            if (options.getDescending().get(i)) {
                orders.add(builder.desc(path));
            } else {
                orders.add(builder.asc(path));
            }
        }

        criteria.select(person)
                .where(predicates.toArray(new Predicate[0]))
                .orderBy(orders);

        return entityManager.createQuery(criteria)
                .setFirstResult(options.getOffset())
                .setMaxResults(options.getPageSize())
                .getResultList();
    }

    private Path<?> fieldPath(Root<Person> person, String field) {
        Path<?> path = person;

        for (String part : field.split("\\.")) {
            path = path.get(part);
        }

        return path;
    }

    private String escapeLike(String value) {
        return value.replace("\\", "\\\\")
                .replace("%", "\\%")
                .replace("_", "\\_");
    }
}
