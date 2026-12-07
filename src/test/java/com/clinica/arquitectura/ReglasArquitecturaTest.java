package com.clinica.arquitectura;

import com.tngtech.archunit.base.DescribedPredicate;
import com.tngtech.archunit.core.importer.ImportOption;
import com.tngtech.archunit.junit.AnalyzeClasses;
import com.tngtech.archunit.junit.ArchTest;
import com.tngtech.archunit.lang.ArchRule;

import static com.tngtech.archunit.core.domain.JavaClass.Predicates.resideInAPackage;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.classes;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;
import static com.tngtech.archunit.library.Architectures.onionArchitecture;
import static com.tngtech.archunit.library.dependencies.SlicesRuleDefinition.slices;

/** Fitness functions de la arquitectura hexagonal. Corren en cada build. */
@AnalyzeClasses(packages = "com.clinica", importOptions = ImportOption.DoNotIncludeTests.class)
class ReglasArquitecturaTest {

    /** Las dependencias apuntan hacia el dominio; los adaptadores no se conocen entre si. */
    @ArchTest
    static final ArchRule regla_de_dependencia = onionArchitecture()
            .domainModels("..solicitudes.dominio..")
            .applicationServices("..solicitudes.aplicacion..")
            .adapter("rest", "..solicitudes.infraestructura.rest..")
            .adapter("persistencia", "..solicitudes.infraestructura.persistencia..")
            .adapter("notificacion", "..solicitudes.infraestructura.notificacion..")
            .adapter("transaccion", "..solicitudes.infraestructura.transaccion..")
            .withOptionalLayers(true)
            // raiz de composicion: unico paquete autorizado a conocer todas las capas
            .ignoreDependency(resideInAPackage("..solicitudes.infraestructura.config.."), DescribedPredicate.alwaysTrue());

    @ArchTest
    static final ArchRule dominio_sin_frameworks = noClasses()
            .that().resideInAPackage("..solicitudes.dominio..")
            .should().dependOnClassesThat().resideInAnyPackage("org.springframework..", "jakarta..", "org.hibernate..",
                    "org.slf4j..", "com.fasterxml..");

    @ArchTest
    static final ArchRule aplicacion_sin_frameworks = noClasses()
            .that().resideInAPackage("..solicitudes.aplicacion..")
            .should().dependOnClassesThat().resideInAnyPackage("org.springframework..", "jakarta..", "org.hibernate..");

    @ArchTest
    static final ArchRule puertos_de_salida_son_interfaces = classes()
            .that().resideInAPackage("..aplicacion.puerto.salida..")
            .should().beInterfaces();

    @ArchTest
    static final ArchRule puertos_de_entrada_casos_de_uso_son_interfaces = classes()
            .that().resideInAPackage("..aplicacion.puerto.entrada..")
            .and().haveSimpleNameNotEndingWith("Exception")
            .and().areNotAssignableTo(Record.class)
            .should().beInterfaces();

    @ArchTest
    static final ArchRule el_controlador_solo_usa_puertos_de_entrada = noClasses()
            .that().resideInAPackage("..infraestructura.rest..")
            .should().dependOnClassesThat().resideInAnyPackage("..aplicacion.casouso..", "..aplicacion.puerto.salida..");

    @ArchTest
    static final ArchRule casos_de_uso_solo_los_instancia_la_raiz_de_composicion = classes()
            .that().resideInAPackage("..aplicacion.casouso..")
            .should().onlyBeAccessed().byAnyPackage("..aplicacion.casouso..", "..infraestructura.config..");

    @ArchTest
    static final ArchRule entidades_jpa_solo_en_persistencia = classes()
            .that().areAnnotatedWith(jakarta.persistence.Entity.class)
            .should().resideInAPackage("..infraestructura.persistencia..");

    @ArchTest
    static final ArchRule configuracion_solo_en_la_raiz = classes()
            .that().areAnnotatedWith(org.springframework.context.annotation.Configuration.class)
            .should().resideInAPackage("..infraestructura.config..");

    @ArchTest
    static final ArchRule sin_ciclos_entre_paquetes = slices()
            .matching("com.clinica.solicitudes.(*)..").should().beFreeOfCycles();
}
