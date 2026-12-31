# Lecteur d'étiquettes (PP-OCRv6)

Modèles « small » de [PaddleOCR](https://github.com/PaddlePaddle/PaddleOCR) (licence Apache 2.0, voir
`LICENSE-PaddleOCR.txt`) : `detection.onnx` trouve les lignes de texte, `lecture.onnx` les lit avec les lettres de
`caracteres.txt`. L'appli Android utilise ces mêmes fichiers (`LecteurModeles.kt`).

Les poids sont arrondis sur 8 bits par `outils/alleger_modeles.py` (31 Mo → 8 Mo) puis remis en nombres à virgule au
chargement : même vitesse, et autant d'étiquettes reconnues lors des essais. Originaux (SHA-256) :

- `PP-OCRv6_small_det.onnx` : d73e0058b7a8086bbd57f3d10b8bcd4ff95363f67e06e2762b5e814fe9c9410e
- `PP-OCRv6_small_rec.onnx` : 5435fd747c9e0efe15a96d0b378d5bd157e9492ed8fd80edf08f30d02fa24634

En cas de changement de modèle, changer aussi le nom du cache `LECTURE` dans `src/jsMain/resources/sw.js`.
