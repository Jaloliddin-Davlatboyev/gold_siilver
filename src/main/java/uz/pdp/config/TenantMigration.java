package uz.pdp.config;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;


@Component
public class TenantMigration {

    @PersistenceContext
    private EntityManager em;

    @Transactional
    public void run() {
        Object first = em.createNativeQuery("select min(id) from profile").getSingleResult();
        if (first != null) {
            long ownerId = ((Number) first).longValue();
            for (String table : List.of("sale", "debtor", "debt_payment")) {
                em.createNativeQuery("update " + table + " set owner_id = :o where owner_id is null")
                        .setParameter("o", ownerId)
                        .executeUpdate();
            }
        }

        @SuppressWarnings("unchecked")
        List<String> oldConstraints = em.createNativeQuery("""
                select c.conname
                from pg_constraint c
                join pg_class t on t.oid = c.conrelid
                where t.relname = 'debtor'
                  and c.contype = 'u'
                  and array_length(c.conkey, 1) = 1
                  and (select a.attname from pg_attribute a
                       where a.attrelid = t.oid and a.attnum = c.conkey[1]) = 'phone'
                """).getResultList();

        for (String name : oldConstraints) {
            em.createNativeQuery("alter table debtor drop constraint \"" + name + "\"").executeUpdate();
        }
    }
}
