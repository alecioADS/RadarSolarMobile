"""Valida estrutura, referências e vínculos do catálogo offline (sem dependências)."""
import json
from pathlib import Path
catalog = json.loads((Path(__file__).resolve().parents[1] / 'app/src/main/assets/encyclopedia.json').read_text())
ids = {a['id'] for a in catalog}
assert len(ids) == len(catalog)
assert {'O Sol', 'Fenômenos solares', 'Impactos na Terra', 'Monitoramento', 'História'} <= {a['category'] for a in catalog}
for a in catalog:
    assert a['title'] and a['summary'] and a['sections'] and a['keywords']
    assert a['sources'] and all(s.startswith('https://') for s in a['sources'])
    assert set(a['related']) <= ids
    assert all(s['title'] and s['text'] for s in a['sections'])
assert any('CME' in a['title'] for a in catalog)
assert {'history', 'glossary', 'comparison'} <= ids
print(f'OK: {len(catalog)} artigos, cinco categorias, fontes HTTPS e todos os vínculos válidos.')
