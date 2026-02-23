package at.highstreeto.spacecrusher;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

import at.highstreeto.spacecrusher.contract.base.ContractObject;
import at.highstreeto.spacecrusher.controller.base.Controller;
import at.highstreeto.spacecrusher.model.base.GameObject;
import at.highstreeto.spacecrusher.view.base.GameObjectView;

import com.badlogic.gdx.graphics.g2d.SpriteBatch;

/**
 * Entit�t eines am Spiel teilnehmenden Clients. Kann mehere Kinder haben, die
 * auch geupdatet und gerendert werden
 *
 * @author Martin
 *
 */
public class GameEntity implements ContractObject {

    private GameObject object;
    private List<GameObjectView> views = new ArrayList<GameObjectView>();
    private List<Controller> controllers = new ArrayList<Controller>();
    private GameEntity parent;
    private List<GameEntity> childs = new ArrayList<GameEntity>();
    private boolean visible = true;

    /**
     * Erstellt ein neue GameEntity mit dem GameOjbect object
     *
     * @param object
     *               Zu verwendentes GameObject
     */
    public GameEntity(GameObject object) {
        this.object = object;
    }

    /**
     * Gibt das uebergeordnete Entity zurueck
     *
     * @return Uebergeordnetes Entity
     */
    public GameEntity getParent() {
        return parent;
    }

    /**
     * Setzt das uebergeordnete Entity
     *
     * @param parent
     *               Neue uebergerodnete Entity
     */
    public void setParent(GameEntity parent) {
        this.parent = parent;
    }

    /**
     * Liefert eine Liste aller zugerodneten Views
     *
     * @return Liste von GameObjectView
     */
    public List<GameObjectView> getViews() {
        return views;
    }

    /**
     * Liefert eine Liste aller zugerodneten Controllers
     *
     * @return Liste von Controller
     */
    public List<Controller> getControllers() {
        return controllers;
    }

    /**
     * Liefert eine Liste aller Kinder
     *
     * @return Liste von GameEntity
     */
    public List<GameEntity> getChilds() {
        return childs;
    }

    /**
     * Fuegt ein Kind hinzu und setzt desen uebergeordnetes Entity auf dieses
     *
     * @param child
     *              Das neue Kind
     */
    public void addChild(GameEntity child) {
        childs.add(child);
        child.setParent(this);
    }

    /**
     * Entfernt ein Kind und setzt desen uebergeordnetes Entity null
     *
     * @param child
     *              Das alte Kind
     */
    public void removeChild(GameEntity child) {
        childs.remove(child);
        child.setParent(null);
    }

    /**
     * Entfernt dieses Entity von seinen Eltern
     */
    public void remove() {
        if (parent != null) {
            parent.removeChild(this);
        }
    }

    /**
     * Liefert das zugrundeliegende GameObject
     *
     * @return GameObject, das alle Daten enthaelt
     */
    public GameObject getObject() {
        return object;
    }

    /**
     * Setzt das zugrundeliegende GameObject
     *
     * @param object
     *               Neue GameObject, das alle Daten enthaelt
     */
    public void setObject(GameObject object) {
        this.object = object;
    }

    /**
     * Sucht ein GameObject in der Baumstruktur der GameEntities und gibt dessen
     * GameEntity zurueck
     *
     * @param gameObject
     *                   Das gesuchte GameObject
     * @return GameEnttiy das gameObject zugeordnet ist oder null
     */
    public GameEntity getEntity(GameObject gameObject) {
        if (object == gameObject) {
            return this;
        }

        Collection<GameEntity> cpyChilds = new ArrayList<GameEntity>(childs);
        for (GameEntity i : cpyChilds) {
            GameEntity objEntity = i.getEntity(gameObject);
            if (objEntity != null) {
                return objEntity;
            }
        }
        return null;
    }

    /**
     * Fuegt eine View am Ende hinzu
     *
     * @param view
     *             Die zu hinzufuegende View
     */
    public void addView(GameObjectView view) {
        views.add(view);
    }

    /**
     * Fuegt eine View am Index index hinzu
     *
     * @param view
     *             Die zu hinzufuegende View
     */
    public void addView(GameObjectView view, int index) {
        views.add(index, view);
    }

    /**
     * Entfernt eine View
     *
     * @param view
     *             Die zu entfernde View
     */
    public void removeView(GameObjectView view) {
        views.remove(view);
    }

    /**
     * Fuegt einen Controller am Ende hinzu
     *
     * @param controller
     *                   neuer Controller
     */
    public void addController(Controller controller) {
        controllers.add(controller);
    }

    /**
     * Entfernt einen Controller
     *
     * @param controller
     *                   Der zu entfernde Controller
     */
    public void removeController(Controller controller) {
        controllers.remove(controller);
    }

    /**
     * Liefert die aktuelle Sichtbarkeit zurueck. (Bei false wird die
     * render()-Methode ignoriert (aiuch fuer alle Kinder!))
     *
     * @return akutelle Sichtbarkeit
     */
    public boolean isVisible() {
        return visible;
    }

    /**
     * Setzt die Sichtbarkeit
     *
     * @param visible
     *                neue Sichtbarkeit
     */
    public void setVisible(boolean visible) {
        this.visible = visible;
    }

    /**
     * Ruft die update()-Methode der Controller auf und auch der Kinder (sollte
     * vor render() aufgerufen werden)
     */
    public void update() {
        for (Controller i : controllers) {
            i.update();
        }

        Collection<GameEntity> cpyChilds = new ArrayList<GameEntity>(childs);
        for (GameEntity i : cpyChilds) {
            i.update();
        }
    }

    /**
     * Zeichnet mithilfe des SpriteBatches und der Views dieses Objekt und
     * dessen Kinder. Wird nur ausgefuehrt wenn visible auf true steht
     *
     * @param spriteBatch
     *                    Der zu verwendete SpriteBatch
     */
    public void render(SpriteBatch spriteBatch) {
        if (visible) {
            for (GameObjectView i : views) {
                i.render(spriteBatch);
            }

            Collection<GameEntity> cpyChilds = new ArrayList<GameEntity>(childs);
            for (GameEntity i : cpyChilds) {
                i.render(spriteBatch);
            }
        }
    }

    @Override
    public void setProperty(String name, Object value) {
        getObject().setProperty(name, value);
    }

    @Override
    public Object getProperty(String name) {
        return getObject().getProperty(name);
    }

    @Override
    public <T> T getProperty(String name, Class<T> tClass) {
        return getObject().getProperty(name, tClass);
    }

    @Override
    public boolean hasProperty(String name) {
        return getObject().hasProperty(name);
    }

    @Override
    public String toString() {
        return "GameEntity [object=" + object + ", views=" + views
                + ", controllers=" + controllers + ", parent=" + parent + "]";
    }
}
