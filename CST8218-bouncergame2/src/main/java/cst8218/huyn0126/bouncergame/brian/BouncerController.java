package cst8218.huyn0126.bouncergame.brian;

import cst8218.huyn0126.bouncergame.brian.ejb.BouncerFacade;
import cst8218.huyn0126.bouncergame.brian.entity.Bouncer;
import cst8218.huyn0126.bouncergame.brian.util.JsfUtil;
import cst8218.huyn0126.bouncergame.brian.util.PaginationHelper;

import java.io.Serializable;
import java.util.ResourceBundle;
import jakarta.annotation.Resource;
import jakarta.ejb.EJB;
import jakarta.inject.Named;
import jakarta.enterprise.context.SessionScoped;
import jakarta.faces.component.UIComponent;
import jakarta.faces.context.FacesContext;
import jakarta.faces.convert.Converter;
import jakarta.faces.convert.FacesConverter;
import jakarta.faces.model.DataModel;
import jakarta.faces.model.ListDataModel;
import jakarta.faces.model.SelectItem;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.PersistenceUnit;
import jakarta.transaction.UserTransaction;

@Named("bouncerController")
@SessionScoped
public class BouncerController implements Serializable {

    @Resource
    private UserTransaction utx = null;
    @PersistenceUnit(unitName = "bouncer_persistence_unit")
    private EntityManagerFactory emf = null;

    private Bouncer current;
    private DataModel items = null;
    private BouncerJpaController jpaController = null;
    private PaginationHelper pagination;
    private int selectedItemIndex;
    @EJB
    private BouncerFacade ejbFacade;

    public BouncerController() {
    }

    public Bouncer getSelected() {
        if (current == null) {
            current = new Bouncer();
            selectedItemIndex = -1;
        }
        return current;
    }

    private BouncerFacade getFacade() {
        return ejbFacade;
    }

    private BouncerJpaController getJpaController() {
        if (jpaController == null) {
            jpaController = new BouncerJpaController(utx, emf);
        }
        return jpaController;
    }

    /**
     * Assignment 2: gets the message bundle in the language selected by the user.
     * ResourceBundle.getBundle("/Bundle") on its own uses the server's default
     * language, so messages would always be in English. Getting the bundle
     * registered as "bundle" in faces-config.xml through JSF uses the current
     * view's locale instead (set by f:view from LocaleBean).
     * @return the Bundle resource bundle for the current locale
     */
    private ResourceBundle getBundle() {
        FacesContext context = FacesContext.getCurrentInstance();
        return context.getApplication().getResourceBundle(context, "bundle");
    }

    public PaginationHelper getPagination() {
        if (pagination == null) {
            pagination = new PaginationHelper(10) {

                @Override
                public int getItemsCount() {
                    return getJpaController().getBouncerCount();
                }

                @Override
                public DataModel createPageDataModel() {
                    return new ListDataModel(getJpaController().findBouncerEntities(getPageSize(), getPageFirstItem()));
                }
            };
        }
        return pagination;
    }

    public String prepareList() {
        recreateModel();
        return "List";
    }

    public String prepareView() {
        current = (Bouncer) getItems().getRowData();
        selectedItemIndex = pagination.getPageFirstItem() + getItems().getRowIndex();
        return "View";
    }

    public String prepareCreate() {
        current = new Bouncer();
        selectedItemIndex = -1;
        return "Create";
    }

    public String create() {
        try {
            getJpaController().create(current);
            JsfUtil.addSuccessMessage(getBundle().getString("BouncerCreated"));
            return prepareCreate();
        } catch (Exception e) {
            JsfUtil.addErrorMessage(e, getBundle().getString("PersistenceErrorOccured"));
            return null;
        }
    }

    public String prepareEdit() {
        current = (Bouncer) getItems().getRowData();
        selectedItemIndex = pagination.getPageFirstItem() + getItems().getRowIndex();
        return "Edit";
    }

    public String update() {
        try {
            getJpaController().edit(current);
            JsfUtil.addSuccessMessage(getBundle().getString("BouncerUpdated"));
            return "View";
        } catch (Exception e) {
            JsfUtil.addErrorMessage(e, getBundle().getString("PersistenceErrorOccured"));
            return null;
        }
    }

    public String destroy() {
        current = (Bouncer) getItems().getRowData();
        selectedItemIndex = pagination.getPageFirstItem() + getItems().getRowIndex();
        performDestroy();
        recreatePagination();
        recreateModel();
        return "List";
    }

    public String destroyAndView() {
        performDestroy();
        recreateModel();
        updateCurrentItem();
        if (selectedItemIndex >= 0) {
            return "View";
        } else {
            // all items were removed - go back to list
            recreateModel();
            return "List";
        }
    }

    private void performDestroy() {
        try {
            getJpaController().destroy(current.getId());
            JsfUtil.addSuccessMessage(getBundle().getString("BouncerDeleted"));
        } catch (Exception e) {
            JsfUtil.addErrorMessage(e, getBundle().getString("PersistenceErrorOccured"));
        }
    }

    private void updateCurrentItem() {
        int count = getJpaController().getBouncerCount();
        if (selectedItemIndex >= count) {
            // selected index cannot be bigger than number of items:
            selectedItemIndex = count - 1;
            // go to previous page if last page disappeared:
            if (pagination.getPageFirstItem() >= count) {
                pagination.previousPage();
            }
        }
        if (selectedItemIndex >= 0) {
            current = getJpaController().findBouncerEntities(1, selectedItemIndex).get(0);
        }
    }

    public DataModel getItems() {
        if (items == null) {
            items = getPagination().createPageDataModel();
        }
        return items;
    }

    private void recreateModel() {
        items = null;
    }

    private void recreatePagination() {
        pagination = null;
    }

    public String next() {
        getPagination().nextPage();
        recreateModel();
        return "List";
    }

    public String previous() {
        getPagination().previousPage();
        recreateModel();
        return "List";
    }

    public SelectItem[] getItemsAvailableSelectMany() {
        return JsfUtil.getSelectItems(getJpaController().findBouncerEntities(), false);
    }

    public SelectItem[] getItemsAvailableSelectOne() {
        return JsfUtil.getSelectItems(getJpaController().findBouncerEntities(), true);
    }

    @FacesConverter(forClass = Bouncer.class)
    public static class BouncerControllerConverter implements Converter {

        @Override
        public Object getAsObject(FacesContext facesContext, UIComponent component, String value) {
            if (value == null || value.length() == 0) {
                return null;
            }
            BouncerController controller = (BouncerController) facesContext.getApplication().getELResolver().
                    getValue(facesContext.getELContext(), null, "bouncerController");
            return controller.getJpaController().findBouncer(getKey(value));
        }

        java.lang.Long getKey(String value) {
            java.lang.Long key;
            key = Long.valueOf(value);
            return key;
        }

        String getStringKey(java.lang.Long value) {
            StringBuilder sb = new StringBuilder();
            sb.append(value);
            return sb.toString();
        }

        @Override
        public String getAsString(FacesContext facesContext, UIComponent component, Object object) {
            if (object == null) {
                return null;
            }
            if (object instanceof Bouncer) {
                Bouncer o = (Bouncer) object;
                return getStringKey(o.getId());
            } else {
                throw new IllegalArgumentException("object " + object + " is of type " + object.getClass().getName() + "; expected type: " + Bouncer.class.getName());
            }
        }

    }

}
