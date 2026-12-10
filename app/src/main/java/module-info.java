// SPDX-License-Identifier: MPL-2.0
import org.jspecify.annotations.NullMarked;

@NullMarked
open module moe.liminal.partlib {
    requires static org.jspecify;
    requires java.sql;
    requires org.firebirdsql.jaybird;
    requires tools.jackson.databind;
    requires dev.kdl4j;
    requires io.github.classgraph;
    requires info.picocli;
}
