package org.openflexo.technologyadapter.json.model.fml;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.List;
import java.util.stream.Collectors;

import org.junit.BeforeClass;
import org.junit.Test;
import org.openflexo.foundation.fml.FMLCompilationUnit;
import org.openflexo.foundation.fml.FlexoBehaviour;
import org.openflexo.foundation.fml.FlexoProperty;
import org.openflexo.foundation.fml.PrimitiveRole;
import org.openflexo.foundation.fml.UnresolvedRole;
import org.openflexo.foundation.fml.rm.CompilationUnitResource;
import org.openflexo.foundation.resource.DirectoryResourceCenter;
import org.openflexo.foundation.test.OpenflexoTestCase;
import org.openflexo.pamela.validation.ValidationModel;
import org.openflexo.ta.json.JSONModelSlot;
import org.openflexo.ta.json.JSONTechnologyAdapter;

/**
 * CORE-D-119: a unit that declares a JSON model slot without the {@code use} of its technology is loaded, and the validation names the
 * missing {@code use}, also when another unit has already activated the JSON technology adapter
 */
public class TestMissingUseDeclaration extends OpenflexoTestCase {

	private static final String BASE = "http://openflexo.org/test/CORE-D-119/";
	private static final String FMLRT = "use org.openflexo.foundation.fml.rt.FMLRTModelSlot as FMLRT;\n";
	private static final String JSON = "use org.openflexo.ta.json.JSONModelSlot as JSON;\n";

	private static final String TYPED_JSON = "use org.openflexo.ta.json.JSONTypedModelSlot as TYPED;\n";

	private static DirectoryResourceCenter resourceCenter;

	@BeforeClass
	public static void createUnits() throws Exception {
		instanciateTestServiceManager(JSONTechnologyAdapter.class);
		File directory = Files.createTempDirectory("MissingUse").toFile();
		directory.deleteOnExit();
		write(directory, "WithUse", FMLRT + JSON, "JSONDocument data with JSONModelSlot();");
		write(directory, "WithoutUse", FMLRT, "JSONDocument data with JSONModelSlot();");
		write(directory, "OtherIdentifier", JSON, "JSONDocument data with OTHER::JSONModelSlot();");
		write(directory, "Qualified", FMLRT, "JSONDocument data with J::JSONModelSlot();");
		write(directory, "QualifiedCorrected", FMLRT + "use org.openflexo.ta.json.JSONModelSlot as J;\n", "JSONDocument data with J::JSONModelSlot();");
		write(directory, "SharedKind", TYPED_JSON, "JSONNode data with OTHER::JSONNodeRole();");
		write(directory, "Implicit", JSON, "String data with PrimitiveRole();");
		write(directory, "Unknown", JSON, "JSONDocument data with NoSuchRole();");
		resourceCenter = DirectoryResourceCenter.instanciateNewDirectoryResourceCenter(directory, serviceManager.getResourceCenterService());
		serviceManager.getResourceCenterService().addToResourceCenters(resourceCenter);
	}

	private static void write(File directory, String name, String uses, String role) throws Exception {
		File unit = new File(new File(directory, name + ".fml"), name + ".fml");
		unit.getParentFile().mkdirs();
		Files.write(unit.toPath(),
				(uses + "import org.openflexo.ta.json.model.JSONDocument;\nimport org.openflexo.ta.json.model.JSONNode;\n\n@URI(\"" + BASE + name + ".fml\")\n@Version(\"0.1\")\nmodel " + name
						+ " {\n  " + role + "\n  String name;\n  public String foo() {\n    return name;\n  }\n}\n")
								.getBytes(StandardCharsets.UTF_8));
	}

	private static FMLCompilationUnit load(String name) throws Exception {
		CompilationUnitResource resource = (CompilationUnitResource) serviceManager.getResourceManager().getResource(BASE + name + ".fml");
		assertNotNull(name, resource);
		FMLCompilationUnit unit = resource.getResourceData();
		assertNotNull(name + " is not loaded", unit);
		// The rest of the unit is there
		assertNotNull(unit.getVirtualModel().getDeclaredProperty("name"));
		assertEquals(1, unit.getVirtualModel().getDeclaredFlexoBehaviours().stream().map(FlexoBehaviour::getName).filter("foo"::equals).count());
		return unit;
	}

	private static List<String> errors(FMLCompilationUnit unit) throws Exception {
		ValidationModel validationModel = serviceManager.getVirtualModelLibrary().getFMLValidationModel();
		return validationModel.validate(unit.getVirtualModel()).getAllErrors().stream().map(validationModel::localizedIssueMessage)
				.collect(Collectors.toList());
	}

	@Test
	public void missingUseIsNamedOnceTheAdapterIsActive() throws Exception {
		FlexoProperty<?> resolved = load("WithUse").getVirtualModel().getDeclaredProperty("data");
		assertTrue(resolved.getClass().getName(), resolved instanceof JSONModelSlot);

		FMLCompilationUnit unit = load("WithoutUse");
		FlexoProperty<?> role = unit.getVirtualModel().getDeclaredProperty("data");
		assertTrue(role.getClass().getName(), role instanceof UnresolvedRole);
		assertEquals(JSON.trim(), ((UnresolvedRole) role).getMissingUseDeclaration());
		// Not declared behind the back of the user
		assertEquals(1, unit.getUseDeclarations().size());
		List<String> errors = errors(unit);
		assertTrue(errors.toString(), errors.stream().anyMatch(e -> e.contains("JSONModelSlot") && e.contains(JSON.trim())));
		assertTrue(unit.getFMLPrettyPrint(), unit.getFMLPrettyPrint().contains("JSONDocument data with JSONModelSlot();"));
	}

	/** The use is there: it is not what is missing */
	@Test
	public void otherMistakesAreNotTakenForAMissingUse() throws Exception {
		assertNull(((UnresolvedRole) load("OtherIdentifier").getVirtualModel().getDeclaredProperty("data")).getMissingUseDeclaration());
		// JSONTypedModelSlot, which is declared, has the kind too
		assertNull(((UnresolvedRole) load("SharedKind").getVirtualModel().getDeclaredProperty("data")).getMissingUseDeclaration());
		assertNull(((UnresolvedRole) load("Unknown").getVirtualModel().getDeclaredProperty("data")).getMissingUseDeclaration());
	}

	/** The declaration given can be written as it is */
	@Test
	public void missingUseHasTheIdentifierWritten() throws Exception {
		assertEquals("use org.openflexo.ta.json.JSONModelSlot as J;",
				((UnresolvedRole) load("Qualified").getVirtualModel().getDeclaredProperty("data")).getMissingUseDeclaration());
		assertTrue(load("QualifiedCorrected").getVirtualModel().getDeclaredProperty("data") instanceof JSONModelSlot);
	}

	/** The kinds of FML-RT need no use */
	@Test
	public void rolesOfFMLRTAreAlwaysThere() throws Exception {
		assertTrue(load("Implicit").getVirtualModel().getDeclaredProperty("data") instanceof PrimitiveRole);
	}
}
