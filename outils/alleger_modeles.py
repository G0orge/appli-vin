"""Allège les modèles de lecture de l'appli web : poids sur 8 bits (un facteur par canal), remis en nombres à virgule au chargement.

Usage : python3 outils/alleger_modeles.py original.onnx allege.onnx      (pip install onnx numpy)
"""
import sys

import numpy as np
import onnx
from onnx import TensorProto, helper, numpy_helper


def alleger(source, destination):
    modele = onnx.load(source)
    graphe = modele.graph
    usage = {}
    for noeud in graphe.node:
        for nom in noeud.input:
            usage.setdefault(nom, noeud.op_type)
    poids, remise = [], []
    for t in graphe.initializer:
        a = numpy_helper.to_array(t)
        if a.dtype != np.float32 or a.size < 1024 or a.ndim < 2:
            poids.append(t)
            continue
        canal = a.ndim - 1 if usage.get(t.name) in ("MatMul", "Gemm") else 0
        autres = tuple(i for i in range(a.ndim) if i != canal)
        facteur = np.maximum(np.abs(a).max(axis=autres, keepdims=True), 1e-12) / 127
        entiers = np.clip(np.round(a / facteur), -127, 127).astype(np.int8)
        poids += [numpy_helper.from_array(entiers, t.name + "_q"), numpy_helper.from_array(facteur.astype(np.float32), t.name + "_s")]
        remise += [helper.make_node("Cast", [t.name + "_q"], [t.name + "_f"], to=TensorProto.FLOAT),
                   helper.make_node("Mul", [t.name + "_f", t.name + "_s"], [t.name])]
    noeuds = remise + list(graphe.node)
    del graphe.node[:], graphe.initializer[:]
    graphe.node.extend(noeuds)
    graphe.initializer.extend(poids)
    onnx.save(modele, destination)


if __name__ == "__main__":
    alleger(*sys.argv[1:3])
