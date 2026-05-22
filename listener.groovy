def impactField = "customfield_XXX"
def urgencyField = "customfield_XXX"

// Pegando valores dos campos "Impacto" e "Urgência"
def impactValue = issue.fields[impactField]?.value
def urgencyValue = issue.fields[urgencyField]?.value

if (!impactValue || !urgencyValue) {
    return
}

// Mapeando os possíveis valores
def impactWeights = [
    "Total (sistema processo parado, multiplas áreas afetadas, atendimento comprometido, Risco financeiro ou contratural, Sem contingência)": 5,
    "Crítico (uma area afetada, operação com restrição, pode gerar atraso relevante)": 4,
    "Alto (Grupo de pessoas afetadas, processo funcionando parcialmente, existe contorno manual)": 3,
    "Médio (usuário individual, erro pontual, sem impacto no processo)": 2,
    "Baixo (não causa impacto/pequenos ajustes/novas configurações)": 1
]

def urgencyWeights = [
    "Alta (processo parado, prazo iminente, cliente aguardando, não pode esperar)": 3,
    "Média (necessita de solução rápida, afetas entregas próximas)": 2,
    "Baixa (não impacta prazos, pode ser planejado)": 1
]

// Calculando score
def impactScore = impactWeights[impactValue] ?: 0
def urgencyScore = urgencyWeights[urgencyValue] ?: 0
def score = impactScore * urgencyScore

// Definindo a prioridade
def priorityName

if (score >= 13) {
    priorityName = "Emergência"
} else if (score >= 9) {
    priorityName = "Crítico"
} else if (score >= 6) {
    priorityName = "Alto"
} else if (score >= 3) {
    priorityName = "Médio"
} else {
    priorityName = "Baixo"
}

// Update no issue via API
def priorityId = get("/rest/api/3/priority")
    .asObject(List)
    .body
    .find { it.name == priorityName }?.id

if (priorityId) {
    put("/rest/api/3/issue/${issue.key}")
        .header("Content-Type", "application/json")
        .body([
            fields: [
                priority: [ id: priorityId ]
            ]
        ])
        .asString()
}