package com.zoonza.punchout;

import com.tngtech.archunit.core.domain.JavaClasses;
import com.tngtech.archunit.core.importer.ClassFileImporter;
import com.tngtech.archunit.core.importer.ImportOption;
import org.junit.jupiter.api.Test;

import static com.tngtech.archunit.library.Architectures.layeredArchitecture;

class LayerDependencyTests {

	private static final String PRESENTATION = "presentation";
	private static final String APPLICATION = "application";
	private static final String DOMAIN = "domain";
	private static final String INFRASTRUCTURE = "infrastructure";

	@Test
	void verifiesLayerDependencies() {
		JavaClasses classes = new ClassFileImporter()
				.withImportOption(new ImportOption.DoNotIncludeTests())
				.importPackagesOf(PunchoutApplication.class);

		layeredArchitecture().consideringOnlyDependenciesInLayers()
				.withOptionalLayers(true)
				.layer(PRESENTATION).definedBy("com.zoonza.punchout..presentation..")
				.layer(APPLICATION).definedBy("com.zoonza.punchout..application..")
				.layer(DOMAIN).definedBy("com.zoonza.punchout..domain..")
				.layer(INFRASTRUCTURE).definedBy("com.zoonza.punchout..infrastructure..")
				.whereLayer(PRESENTATION).mayOnlyAccessLayers(APPLICATION)
				.whereLayer(APPLICATION).mayOnlyAccessLayers(DOMAIN)
				.whereLayer(INFRASTRUCTURE).mayOnlyAccessLayers(DOMAIN, APPLICATION)
				.whereLayer(DOMAIN).mayNotAccessAnyLayer()
				.check(classes);
	}
}
