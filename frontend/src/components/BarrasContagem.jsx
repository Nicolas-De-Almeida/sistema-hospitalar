import LinhaEstado from './LinhaEstado'

// Cada item mostra o nome, o total e uma barra proporcional ao maior total
export default function BarrasContagem({ titulo, itens, carregando, erro, vazio }) {
    const maior = Math.max(1, ...itens.map((item) => item.total))

    return (
        <div className="bg-white border border-slate-200 rounded-2xl shadow-sm overflow-hidden">
            <div className="p-5 border-b border-slate-100">
                <h2 className="font-bold text-slate-800 text-base">{titulo}</h2>
            </div>
            <table className="w-full text-xs">
                <tbody>
                    <LinhaEstado colunas={1} carregando={carregando} erro={erro}
                        quantidade={itens.length} vazio={vazio}/>
                </tbody>
            </table>
            <ul className="p-5 space-y-4">
                {itens.map((item) => (
                    <li key={item.rotulo}>
                        <div className="flex justify-between text-xs mb-1">
                            <span className="font-semibold text-slate-700">{item.rotulo}</span>
                            <span className="font-bold text-slate-800">{item.total}</span>
                        </div>
                        <div className="h-2 rounded-full bg-slate-100">
                            <div className="h-2 rounded-full bg-cyan-800"
                                style={{ width: `${(item.total / maior) * 100}%` }}/>
                        </div>
                    </li>
                ))}
            </ul>
        </div>
    )
}