import ast
from pathlib import Path


ROOT = Path(__file__).parents[1]
PACKAGE_ROOT = ROOT / "town_xmas"


def imported_modules(module_path: Path) -> set[str]:
    tree = ast.parse(module_path.read_text(encoding="utf-8"))
    imports: set[str] = set()
    for node in ast.walk(tree):
        if isinstance(node, ast.Import):
            imports.update(alias.name for alias in node.names)
        elif isinstance(node, ast.ImportFrom) and node.module:
            imports.add(node.module)
    return imports


def modules_in(prefix: str) -> list[tuple[Path, set[str]]]:
    package = ROOT.joinpath(*prefix.replace(".", "/").split("/"))
    return [
        (path, imported_modules(path))
        for path in package.rglob("*.py")
    ]


def test_water_domain_depends_on_no_other_layer():
    forbidden = (
        "town_xmas.water_distribution.application",
        "town_xmas.water_distribution.interface",
        "town_xmas.water_distribution.persistence",
        "town_xmas.water_distribution.valve_handler",
    )
    for _, imports in modules_in("town_xmas/water_distribution/domain".replace("/", ".")):
        assert not any(
            module == forbidden_prefix or module.startswith(f"{forbidden_prefix}.")
            for forbidden_prefix in forbidden
            for module in imports
        )


def test_water_application_does_not_depend_on_adapters():
    forbidden = (
        "town_xmas.water_distribution.interface",
        "town_xmas.water_distribution.persistence",
        "town_xmas.water_distribution.valve_handler",
    )
    for _, imports in modules_in("town_xmas/water_distribution/application".replace("/", ".")):
        assert not any(
            module == forbidden_prefix or module.startswith(f"{forbidden_prefix}.")
            for forbidden_prefix in forbidden
            for module in imports
        )


def test_water_interface_does_not_depend_on_secondary_adapters():
    forbidden = (
        "town_xmas.water_distribution.persistence",
        "town_xmas.water_distribution.valve_handler",
    )
    for _, imports in modules_in("town_xmas/water_distribution/interface".replace("/", ".")):
        assert not any(
            module == forbidden_prefix or module.startswith(f"{forbidden_prefix}.")
            for forbidden_prefix in forbidden
            for module in imports
        )


def test_water_secondary_adapters_do_not_depend_on_interface():
    forbidden = "town_xmas.water_distribution.interface"
    for _, imports in modules_in("town_xmas/infrastructure"):
        assert not any(
            module == forbidden or module.startswith(f"{forbidden}.")
            for module in imports
        )


def test_dashboard_domain_does_not_depend_on_water_distribution():
    forbidden = "town_xmas.water_distribution"
    for _, imports in modules_in("town_xmas/dashboard/domain"):
        assert not any(
            module == forbidden or module.startswith(f"{forbidden}.")
            for module in imports
        )


def test_water_distribution_does_not_depend_on_dashboard():
    forbidden = "town_xmas.dashboard"
    for _, imports in modules_in("town_xmas/water_distribution"):
        assert not any(
            module == forbidden or module.startswith(f"{forbidden}.")
            for module in imports
        )
