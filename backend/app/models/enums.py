from enum import Enum

class AssetType(str, Enum):
    ACAO = "ACAO"
    FII = "FII"
    ETF = "ETF"
    CRIPTOATIVOS = "CRYPTO"