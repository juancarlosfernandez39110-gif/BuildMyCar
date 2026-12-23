import { Route, Routes, useLocation, useMatch } from 'react-router';
import { SuggestionsPage } from './ai/SuggestionsPage';
import { SummaryPage } from './ai/SummaryPage';
import { AuthPage } from './auth/AuthPage';
import { BudgetPage } from './budget/BudgetPage';
import { CarFormPage } from './garage/CarFormPage';
import { CarPage } from './garage/CarPage';
import { GaragePage } from './garage/GaragePage';
import { GuidePage } from './homologation/GuidePage';
import { ProjectHomologationPage } from './homologation/ProjectHomologationPage';
import { MaintenancePage } from './maintenance/MaintenancePage';
import { RecordFormPage } from './maintenance/RecordFormPage';
import { ReminderFormPage } from './maintenance/ReminderFormPage';
import { ModificationFormPage } from './modification/ModificationFormPage';
import { CatalogPage } from './part/CatalogPage';
import { PartFormPage } from './part/PartFormPage';
import { PhotoFormPage } from './photo/PhotoFormPage';
import { PhotosPage } from './photo/PhotosPage';
import { PowerFormPage } from './power/PowerFormPage';
import { PowerPage } from './power/PowerPage';
import { ProjectFormPage } from './project/ProjectFormPage';
import { ProjectPage } from './project/ProjectPage';
import { useToken } from './session/session';
import { BuildPage } from './social/BuildPage';
import { ExplorePage } from './social/ExplorePage';
import { ModerationPage } from './social/ModerationPage';
import { OwnProfilePage } from './social/OwnProfilePage';
import { ProfilePage } from './social/ProfilePage';
import { QrPage } from './social/QrPage';
import { ScannedBuildPage } from './social/ScannedBuildPage';
import { SharingPage } from './social/SharingPage';
import { Header } from './ui/Header';
import { Page } from './ui/Page';
import { VideoPage } from './video/VideoPage';
import { WishlistPage } from './wishlist/WishlistPage';

export function App() {
  const token = useToken();
  const { pathname } = useLocation();
  const scanned = useMatch('/qr/:code')?.params.code;

  // Lo que abre un QR se ve también sin cuenta.
  if (scanned) {
    return <ScannedBuildPage key={scanned} code={scanned} />;
  }
  if (!token) {
    return <AuthPage />;
  }
  // Con la clave, cada dirección empieza de cero y nunca enseña un momento los datos de la anterior.
  return (
    <>
      <Header key={token} />
      <Routes key={`${token} ${pathname}`}>
        <Route path="/" element={<GaragePage />} />
        <Route path="/coches/nuevo" element={<CarFormPage />} />
        <Route path="/coches/:id" element={<CarPage />} />
        <Route path="/coches/:id/editar" element={<CarFormPage editing />} />
        <Route path="/coches/:id/presupuesto" element={<BudgetPage of="car" />} />
        <Route path="/coches/:id/fotos" element={<PhotosPage of="car" />} />
        <Route path="/coches/:id/fotos/nueva" element={<PhotoFormPage of="car" />} />
        <Route path="/coches/:id/mantenimiento" element={<MaintenancePage />} />
        <Route path="/coches/:id/mantenimiento/nuevo" element={<RecordFormPage of="car" />} />
        <Route path="/coches/:id/avisos/nuevo" element={<ReminderFormPage />} />
        <Route path="/avisos/:id" element={<ReminderFormPage editing />} />
        <Route path="/avisos/:id/hecho" element={<RecordFormPage of="reminder" />} />
        <Route path="/mantenimiento/:id" element={<RecordFormPage of="record" />} />
        <Route path="/coches/:id/proyectos/nuevo" element={<ProjectFormPage />} />
        <Route path="/coches/:id/potencia" element={<PowerPage />} />
        <Route path="/coches/:id/potencia/nueva" element={<PowerFormPage />} />
        <Route path="/potencia/:id" element={<PowerFormPage editing />} />
        <Route path="/proyectos/:id" element={<ProjectPage />} />
        <Route path="/proyectos/:id/editar" element={<ProjectFormPage editing />} />
        <Route path="/proyectos/:id/presupuesto" element={<BudgetPage of="project" />} />
        <Route path="/proyectos/:id/compartir" element={<SharingPage />} />
        <Route path="/proyectos/:id/fotos" element={<PhotosPage of="project" />} />
        <Route path="/proyectos/:id/fotos/nueva" element={<PhotoFormPage of="project" />} />
        <Route path="/proyectos/:id/video" element={<VideoPage />} />
        <Route path="/proyectos/:id/modificaciones/nueva" element={<ModificationFormPage />} />
        <Route path="/proyectos/:id/piezas" element={<CatalogPage choosing />} />
        <Route path="/proyectos/:id/ideas" element={<SuggestionsPage />} />
        <Route path="/proyectos/:id/resumen" element={<SummaryPage />} />
        <Route path="/proyectos/:id/homologacion" element={<ProjectHomologationPage />} />
        <Route path="/modificaciones/:id" element={<ModificationFormPage editing />} />
        <Route path="/fotos/:id" element={<PhotoFormPage />} />
        <Route path="/catalogo" element={<CatalogPage />} />
        <Route path="/catalogo/nueva" element={<PartFormPage />} />
        <Route path="/catalogo/:id" element={<PartFormPage editing />} />
        <Route path="/homologacion" element={<GuidePage />} />
        <Route path="/deseos" element={<WishlistPage />} />
        <Route path="/explorar" element={<ExplorePage />} />
        <Route path="/builds/:id" element={<BuildPage />} />
        <Route path="/builds/:id/qr" element={<QrPage />} />
        <Route path="/perfiles/:username" element={<ProfilePage />} />
        <Route path="/perfil" element={<OwnProfilePage />} />
        <Route path="/moderacion" element={<ModerationPage />} />
        <Route
          path="*"
          element={
            <Page title="Esta página no existe" back={{ to: '/', label: 'Mi garaje' }}>
              <p className="soft">Comprueba la dirección o vuelve a tu garaje.</p>
            </Page>
          }
        />
      </Routes>
    </>
  );
}
