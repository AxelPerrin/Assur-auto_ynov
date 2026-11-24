package fr.td.declaration;

import java.util.List;
import java.util.Objects;

/** Photos jointes à la déclaration. */
public record Photos(List<String> fichiers) {

    public Photos {
        fichiers = List.copyOf(Objects.requireNonNull(fichiers));
    }
}
