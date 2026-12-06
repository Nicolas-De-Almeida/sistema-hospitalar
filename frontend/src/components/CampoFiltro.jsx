const classeSelect = 'w-full px-3 py-2 border border-slate-200 rounded-lg text-sm text-slate-800 bg-white focus:outline-none focus:border-cyan-700 transition-colors'

// Caixa de seleção pra filtrar uma lista.
export default function CampoFiltro({ rotulo, valor, onChange, opcoes, textoTodos = 'Todos' }) {
    return (
        <div>
            <label className="block text-[11px] font-bold text-slate-400 uppercase tracking-wider mb-1">{rotulo}</label>
            <select value={valor} onChange={(e) => onChange(e.target.value)} className={classeSelect}>
                <option value="">{textoTodos}</option>
                {opcoes.map((opcao) => (
                    <option key={opcao.valor} value={opcao.valor}>{opcao.texto}</option>
                ))}
            </select>
        </div>
    )
}