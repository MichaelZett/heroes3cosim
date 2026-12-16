import { afterEach, beforeEach, describe, expect, it } from 'vitest';
import { render, screen, waitFor, within } from '@testing-library/react';
import userEvent from '@testing-library/user-event';
import { QueryClient, QueryClientProvider } from '@tanstack/react-query';
import { MemoryRouter } from 'react-router-dom';
import { http, HttpResponse } from 'msw';
import type { FactionMatrixRequestDto } from '../../shared/api/types';
import FactionMatrixPage from './FactionMatrixPage';
import { useFactionMatrixStore } from './factionMatrixStore';
import { server } from '../../test/setup';

function renderPage() {
  const queryClient = new QueryClient({
    defaultOptions: { queries: { retry: false }, mutations: { retry: false } },
  });
  return render(
    <QueryClientProvider client={queryClient}>
      <MemoryRouter initialEntries={['/factions']}>
        <FactionMatrixPage />
      </MemoryRouter>
    </QueryClientProvider>,
  );
}

beforeEach(() => {
  useFactionMatrixStore.getState().reset();
});

afterEach(() => {
  server.resetHandlers();
});

describe('FactionMatrixPage', () => {
  it('counts the battles from towns, seeds and solvers', async () => {
    const user = userEvent.setup();
    renderPage();
    // 9 Städte × 9 × 10 Seeds × 2 Solver
    expect(screen.getByText('9 Städte, insgesamt 1620 Kämpfe.')).toBeInTheDocument();

    await user.click(screen.getByLabelText('Greedy'));
    await user.click(screen.getByLabelText('Castle'));

    expect(screen.getByText('8 Städte, insgesamt 640 Kämpfe.')).toBeInTheDocument();
  });

  it('disables the start without two towns or a solver', async () => {
    const user = userEvent.setup();
    renderPage();
    const start = screen.getByRole('button', { name: /Auswertung starten/ });

    await user.click(screen.getByLabelText('Greedy'));
    await user.click(screen.getByLabelText('Strategic'));
    expect(start).toBeDisabled();

    await user.click(screen.getByLabelText('Strategic'));
    useFactionMatrixStore.getState().setForm({ factions: ['CASTLE'] });
    await waitFor(() => expect(start).toBeDisabled());
  });

  it('sends the options and shows ranking and matrix per solver', async () => {
    let sent: FactionMatrixRequestDto | null = null;
    server.use(
      http.post('*/api/experiments/faction-matrix', async ({ request }) => {
        sent = (await request.json()) as FactionMatrixRequestDto;
        return HttpResponse.json({
          jobId: 'job',
          status: 'RUNNING',
          completed: 0,
          total: 8,
          report: null,
          error: null,
        });
      }),
    );
    const user = userEvent.setup();
    renderPage();
    await user.selectOptions(screen.getByLabelText('Gelände'), 'WATER');
    expect(screen.getByLabelText('Magisches Gelände')).toBeDisabled();
    await user.selectOptions(screen.getByLabelText('Anführer'), 'NONE');
    expect(screen.getByLabelText('Heldenlevel')).toBeDisabled();
    expect(screen.getByLabelText('Wahl beim Aufstieg')).toBeDisabled();
    expect(screen.getByLabelText('Kriegsmaschinen')).toBeDisabled();
    await user.click(screen.getByLabelText('Gleiches Gold'));

    await user.click(screen.getByRole('button', { name: /Auswertung starten/ }));

    const matrix = await screen.findByRole('table', { name: 'Siegquoten Strategic' });
    expect(sent).toMatchObject({
      terrain: 'WATER',
      magicTerrain: null,
      leader: 'NONE',
      heroLevel: 1,
      skillChoice: 'GAME',
      warMachines: false,
      homeTerrain: false,
      equalGold: true,
      weeks: 1,
    });
    expect(
      screen.getByText('Gold je Armee: Castle 14430 (Caitlin) · Tower 14680 (Aine)'),
    ).toBeInTheDocument();
    expect(
      screen.getByText(
        /Magier der Fraktion, Level 10, Kampf-optimiert, mit Kriegsmaschinen, Gold der Wochenproduktion, Heimatgelände des Verteidigers/,
      ),
    ).toBeInTheDocument();
    expect(
      within(matrix)
        .getAllByRole('cell')
        .map((c) => c.textContent),
    ).toEqual(['50%', '75%', '25%', '100%']);
    expect(screen.getByText(/Seitenlast im Spiegel Ø\|Δ0,5\| = 0\.250/)).toBeInTheDocument();
    expect(useFactionMatrixStore.getState().report?.matrices).toHaveLength(1);
  });

  it('sends mages with level, war machines and the home terrain of the defender', async () => {
    let sent: FactionMatrixRequestDto | null = null;
    server.use(
      http.post('*/api/experiments/faction-matrix', async ({ request }) => {
        sent = (await request.json()) as FactionMatrixRequestDto;
        return HttpResponse.json({ message: 'stop' }, { status: 500 });
      }),
    );
    const user = userEvent.setup();
    renderPage();
    await user.selectOptions(screen.getByLabelText('Magisches Gelände'), 'MAGIC_PLAINS');
    await user.selectOptions(screen.getByLabelText('Gelände'), 'HOME');
    expect(screen.getByLabelText('Magisches Gelände')).toBeDisabled();
    await user.selectOptions(screen.getByLabelText('Anführer'), 'MAGE');
    const level = screen.getByLabelText('Heldenlevel');
    await user.tripleClick(level);
    await user.keyboard('15');
    await user.selectOptions(screen.getByLabelText('Wahl beim Aufstieg'), 'COMBAT');
    await user.click(screen.getByLabelText('Kriegsmaschinen'));

    await user.click(screen.getByRole('button', { name: /Auswertung starten/ }));

    await waitFor(() =>
      expect(sent).toMatchObject({
        leader: 'MAGE',
        heroLevel: 15,
        skillChoice: 'COMBAT',
        warMachines: true,
        terrain: null,
        magicTerrain: null,
        homeTerrain: true,
      }),
    );
  });

  it('shows an error when the endpoint fails', async () => {
    server.use(
      http.post('*/api/experiments/faction-matrix', () =>
        HttpResponse.json({ message: 'boom' }, { status: 500 }),
      ),
    );
    const user = userEvent.setup();
    renderPage();

    await user.click(screen.getByRole('button', { name: /Auswertung starten/ }));

    await waitFor(() => expect(screen.getByText(/Auswertung fehlgeschlagen/)).toBeInTheDocument());
  });
});
