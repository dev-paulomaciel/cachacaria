package cachacaria.view;

import cachacaria.service.RegraNegocioException;

@FunctionalInterface
public interface Acao<T> {
    void executar(T objeto) throws RegraNegocioException;
}
