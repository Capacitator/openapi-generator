package org.openapitools.codegen.typescript.reduxquery;

import org.openapitools.codegen.DefaultGenerator;
import org.openapitools.codegen.config.CodegenConfigurator;
import org.openapitools.codegen.typescript.TypeScriptGroups;
import org.testng.annotations.Test;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.assertj.core.api.Assertions.assertThat;

@Test(groups = {TypeScriptGroups.TYPESCRIPT})
public class TypeScriptReduxQueryClientCodegenTest {

    @Test
    public void testAllOfOwnProperties() throws Exception {
        final File output = Files.createTempDirectory("typescript_redux_query_allof_").toFile();
        output.deleteOnExit();
        final CodegenConfigurator configurator = new CodegenConfigurator()
                .setGeneratorName("typescript-redux-query")
                .setInputSpec("src/test/resources/3_0/typescript-redux-query/allof-own-properties.yaml")
                .setOutputDir(output.getAbsolutePath().replace("\\", "/"));
        new DefaultGenerator().opts(configurator.toClientOptInput()).generate().forEach(File::deleteOnExit);

        Path models = output.toPath().resolve("src/models");
        // Base and Owner were extended without being imported.
        assertThat(models.resolve("Plain.ts")).content()
                .contains("export interface Plain  {", "    id: number;", "    name?: string;")
                .doesNotContain("extends", "BaseFromJSON");
        assertThat(models.resolve("Item.ts")).content()
                .contains("    id: number;", "    note: string;", "    kind: ItemKindEnum;", "    owner?: Owner;", "    created?: Date;")
                .contains("export enum ItemKindEnum {")
                .contains("'owner': !exists(json, 'owner') ? undefined : OwnerFromJSON(json['owner']),")
                .contains("'created': value.created === undefined ? undefined : value.created.toISOString(),");
        // A parent with a discriminator is still extended, and its properties are not declared again.
        assertThat(models.resolve("Cat.ts")).content()
                .contains("export interface Cat extends Animal {", "    name?: string;", "    lives?: number;")
                .contains("        ...AnimalFromJSON(json),\n        'name': ")
                .contains("        ...AnimalToJSON(value),\n        'name': ")
                .doesNotContain("petType");
        assertThat(models.resolve("RobotCat.ts")).content()
                .contains("    AnimalFromJSON,\n", "    VehicleFromJSON,\n")
                .contains("export interface RobotCat extends Animal, Vehicle {", "    battery?: number;")
                .contains("        ...AnimalFromJSON(json),\n        ...VehicleFromJSON(json),\n        'battery': ")
                .doesNotContain("vehicleType", "built");
        // Without own properties the parent still has to convert its dates.
        assertThat(models.resolve("Dog.ts")).content()
                .contains("export interface Dog extends Animal {\n    [key: string]: string | any;\n}")
                .contains("    return {\n            ...json,\n        ...AnimalFromJSON(json),\n    };")
                .contains("    return {\n            ...value,\n        ...AnimalToJSON(value),\n    };");
    }
}
