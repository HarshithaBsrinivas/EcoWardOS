import io
from PIL import Image
from fastapi.testclient import TestClient
from app.main import app

client = TestClient(app)


def _generate_test_image(color: tuple, size: tuple = (200, 200)) -> bytes:
    """Helper to create a solid RGB image in memory."""
    img = Image.new("RGB", size, color=color)
    buf = io.BytesIO()
    img.save(buf, format="JPEG")
    return buf.getvalue()


def test_health():
    response = client.get("/health")
    assert response.status_code == 200
    assert response.json()["status"] == "UP"


def test_analyze_healthy_tree():
    # Green foliage dominant image: R=40, G=170, B=50
    image_bytes = _generate_test_image((40, 170, 50))
    response = client.post(
        "/api/v1/analyze-tree",
        files={"file": ("healthy_tree.jpg", image_bytes, "image/jpeg")},
    )
    assert response.status_code == 200
    data = response.json()
    assert data["condition"] == "HEALTHY"
    assert data["severity"] == "LOW"
    assert data["confidence"] > 0.70
    assert len(data["visible_indicators"]) > 0
    assert "recommendation" in data
    assert "explanation" in data


def test_analyze_chlorotic_diseased_tree():
    # Yellow chlorotic foliage: R=200, G=195, B=40
    image_bytes = _generate_test_image((200, 195, 40))
    response = client.post(
        "/api/v1/analyze-tree",
        files={"file": ("chlorosis_tree.jpg", image_bytes, "image/jpeg")},
    )
    assert response.status_code == 200
    data = response.json()
    assert data["condition"] in ["POSSIBLY_DISEASED", "STRESSED_DRY"]
    assert data["severity"] in ["HIGH", "MEDIUM"]


def test_analyze_dry_critical_tree():
    # Brown withered/necrotic foliage: R=150, G=75, B=30
    image_bytes = _generate_test_image((150, 75, 30))
    response = client.post(
        "/api/v1/analyze-tree",
        files={"file": ("critical_tree.jpg", image_bytes, "image/jpeg")},
    )
    assert response.status_code == 200
    data = response.json()
    assert data["condition"] in ["CRITICAL", "STRESSED_DRY"]
    assert data["severity"] in ["CRITICAL", "HIGH", "MEDIUM"]


def test_analyze_blank_noise_insufficient_evidence():
    # Solid black image
    image_bytes = _generate_test_image((0, 0, 0))
    response = client.post(
        "/api/v1/analyze-tree",
        files={"file": ("blank.jpg", image_bytes, "image/jpeg")},
    )
    assert response.status_code == 200
    data = response.json()
    assert data["condition"] == "INSUFFICIENT_EVIDENCE"
    assert data["confidence"] == 0.0
    assert data["uncertainty_warning"] is True


def test_analyze_empty_file_fails():
    response = client.post(
        "/api/v1/analyze-tree",
        files={"file": ("empty.jpg", b"", "image/jpeg")},
    )
    assert response.status_code == 400
