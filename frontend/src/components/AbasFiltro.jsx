// Botões lado a lado para escolher filtro
export default function AbasFiltro({ opcoes, valor, onChange }) {
    return (
        <div className="flex flex-wrap gap-2">
            {opcoes.map((opcao) => {
                const ativa = opcao.valor === valor
                return (
                    <button
                        key={opcao.valor}
                        type="button"
                        onClick={() => onChange(opcao.valor)}
                        className={`px-3.5 py-1.5 rounded-lg text-xs font-semibold border transition-colors cursor-pointer ${
                            ativa
                                ? 'bg-cyan-800 text-white border-cyan-800'
                                : 'bg-white text-slate-600 border-slate-200 hover:bg-slate-50'
                        }`}>
                        {opcao.texto}
                    </button>
                )
            })}
        </div>
    )
}