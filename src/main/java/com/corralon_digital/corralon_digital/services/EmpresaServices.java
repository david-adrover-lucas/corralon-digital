package com.corralon_digital.corralon_digital.services;

import java.util.List;

import org.springframework.stereotype.Service;

import com.corralon_digital.corralon_digital.models.CondicionIVA;
import com.corralon_digital.corralon_digital.models.Empresa;
import com.corralon_digital.corralon_digital.models.EstadoAprobacion;
import com.corralon_digital.corralon_digital.models.TipoEmpresa;
import com.corralon_digital.corralon_digital.repository.EmpresaRepository;

@Service
public class EmpresaServices {
    private EmpresaRepository empresaRepository;

    public EmpresaServices(EmpresaRepository empresaRepository) {
        this.empresaRepository = empresaRepository;
    }

    // Métodos públicos
    public void guardarEmpresa(Empresa empresa) {
        Empresa empresaLimpia = validarEmpresa(empresa);
        empresaRepository.save(empresaLimpia);
    }

    public void editarEmpresa(Long id, String nombre) {
        Empresa empresa = empresaRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Empresa no encontrada con el ID: " + id));
        empresa.setRazon_social(validarString(nombre, "Razón Social"));
        empresaRepository.save(empresa);
    }

    public void eliminarEmpresa(Long id) {
        Empresa empresa = empresaRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Empresa no encontrada con el ID: " + id));
        empresaRepository.delete(empresa);
    }

    public List<Empresa> listarEmpresa() {
        return empresaRepository.findAll();
    }

    // Métodos personalizados
    public List<Empresa> listarRazonSocial(String razonSocial) {
        String razonSocialLimpia = validarString(razonSocial, "Razón Social");
        return empresaRepository.findByRazon_social(razonSocialLimpia);
    }

    public List<Empresa> listarCuit(String cuit) {
        String cuitLimpio = validarCuit(cuit);
        return empresaRepository.findByCuit(cuitLimpio);
    }

    public List<Empresa> listarCondicionIva(CondicionIVA condicionIva) {
        if (condicionIva == null) {
            throw new RuntimeException("Ingrese condición IVA");
        }
        return empresaRepository.findByCondicion_iva(condicionIva);
    }

    public List<Empresa> listarTipoEmpresa(TipoEmpresa tipoEmpresa) {
        if (tipoEmpresa == null) {
            throw new RuntimeException("Ingrese tipo de empresa");
        }
        return empresaRepository.findByTipo_empresa(tipoEmpresa);
    }

    public List<Empresa> listarEstadoAprobacion(EstadoAprobacion estadoAprobacion) {
        if (estadoAprobacion == null) {
            throw new RuntimeException("Ingrese estado de aprobación");
        }
        return empresaRepository.findByEstado_aprobacion(estadoAprobacion);
    }

    // Métodos privados
    private Empresa validarEmpresa(Empresa empresa) {
        if (empresa == null) {
            throw new RuntimeException("Empresa inexistente");
        }

        Empresa empresaLimpia = new Empresa();

        if (empresa.getUsuario() == null) {
            throw new RuntimeException("Ingrese usuario");
        }
        empresaLimpia.setUsuario(empresa.getUsuario());
        empresaLimpia.setRazon_social(validarString(empresa.getRazon_social(), "Razón Social"));
        empresaLimpia.setCuit(validarCuit(empresa.getCuit()));

        if (empresa.getCondicion_iva() == null) {
            throw new RuntimeException("Ingrese condición IVA");
        }
        empresaLimpia.setCondicion_iva(empresa.getCondicion_iva());
        empresaLimpia.setDireccion_fiscal(validarString(empresa.getDireccion_fiscal(), "Dirección fiscal"));
        empresaLimpia.setDireccion_comercial(validarString(empresa.getDireccion_comercial(), "Dirección comercial"));
        empresaLimpia.setRepresentante_legal(validarString(empresa.getRepresentante_legal(), "Representante legal"));

        if (empresa.getTipo_empresa() == null) {
            throw new RuntimeException("Ingrese tipo de empresa");
        }
        empresaLimpia.setTipo_empresa(empresa.getTipo_empresa());

        if (empresa.getEstado_aprobacion() == null) {
            empresaLimpia.setEstado_aprobacion(EstadoAprobacion.PENDIENTE);
        } else {
            empresaLimpia.setEstado_aprobacion(empresa.getEstado_aprobacion());
        }

        empresaLimpia.setAdminAprobador(empresa.getAdminAprobador());
        return empresaLimpia;
    }

    private String validarString(String valor, String campo) {
        if (valor == null || valor.strip().isEmpty()) {
            throw new RuntimeException("Ingrese " + campo);
        }
        return valor.strip();
    }

    private String validarCuit(String cuit) {
        if (cuit == null || cuit.strip().isEmpty()) {
            throw new RuntimeException("CUIT erróneo");
        }
        String cuitLimpio = cuit.strip().replace("-", "");
        if (cuitLimpio.length() != 11) {
            throw new RuntimeException("CUIT erróneo");
        }
        return cuitLimpio;
    }
}
