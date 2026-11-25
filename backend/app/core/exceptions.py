class AssetNotFoundError(Exception):
    """Raised when an asset does not exist."""

class AssetAlreadyExistsError(Exception):
    """Raised when an asset ticker already exists."""

    