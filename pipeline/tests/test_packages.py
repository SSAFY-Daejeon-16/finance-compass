import importlib

import pytest

PACKAGES = ["fc_common", "fc_analytics", "fc_collect", "fc_pipeline", "fc_events", "fc_spark_jobs"]


@pytest.mark.parametrize("name", PACKAGES)
def test_package_is_importable(name: str) -> None:
    importlib.import_module(name)
